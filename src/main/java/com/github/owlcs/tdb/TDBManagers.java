/*
 * This file is part of the ONT API.
 * The contents of this file are subject to the LGPL License, Version 3.0.
 * Copyright (c) 2024, owl.cs group.
 *
 * This program is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License for more details.
 * You should have received a copy of the GNU General Public License along with this program.  If not, see http://www.gnu.org/licenses/.
 *
 * Alternatively, the contents of this file may be used under the terms of the Apache License, Version 2.0 in which case, the provisions of the Apache License Version 2.0 are applicable instead of those above.
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in compliance with the License. You may obtain a copy of the License at http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the specific language governing permissions and limitations under the License.
 */

package com.github.owlcs.tdb;

import com.github.owlcs.ontapi.DataFactory;
import com.github.owlcs.ontapi.OWLFactoryWrapper;
import com.github.owlcs.ontapi.OntApiException;
import com.github.owlcs.ontapi.OntGraphDocumentSource;
import com.github.owlcs.ontapi.OntManagers;
import com.github.owlcs.ontapi.Ontology;
import com.github.owlcs.ontapi.OntologyBuilderImpl;
import com.github.owlcs.ontapi.OntologyCreator;
import com.github.owlcs.ontapi.OntologyFactory;
import com.github.owlcs.ontapi.OntologyLoaderImpl;
import com.github.owlcs.ontapi.OntologyManager;
import com.github.owlcs.ontapi.OntologyManagerImpl;
import com.github.owlcs.ontapi.config.OntLoaderConfiguration;
import org.apache.jena.graph.Graph;
import org.apache.jena.graph.Node;
import org.apache.jena.graph.NodeFactory;
import org.apache.jena.query.Dataset;
import org.apache.jena.sparql.core.DatasetGraph;
import org.apache.jena.tdb2.TDB2Factory;
import org.semanticweb.owlapi.io.OWLOntologyDocumentSource;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLOntologyCreationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReadWriteLock;

public class TDBManagers {
    public static String STORE_LOCATION = "tdb2store";

    private static final Logger LOGGER = LoggerFactory.getLogger(TDBManagers.class);

    private static final Map<Dataset, ReadWriteLock> cache = new ConcurrentHashMap<>();

    public static OntologyManager createTDB2OntologyManager() {
        return createTDB2OntologyManager(STORE_LOCATION);
    }

    public static OntologyManager createTDB2OntologyManager(String location) {
        return createOntologyManager(TDB2Factory.connectDataset(location));
    }

    public static OntologyManager createOntologyManager(Dataset ds) {
        DataFactory df = OntManagers.ONTAPIProfile.DEFAULT_DATA_FACTORY;
        DatasetGraph dg = ds.asDatasetGraph();
        LOGGER.info("Dataset Graphs: {}", DSUtils.getGraphIds(ds));
        List<IRI> documents = new ArrayList<>();
        OntologyFactory.Loader loader = new OntologyLoaderImpl(new OWLFactoryWrapper()) {

            @Override
            public Ontology loadOntology(OntologyCreator builder,
                                         OntologyManager manager,
                                         OWLOntologyDocumentSource source,
                                         OntLoaderConfiguration config) throws OWLOntologyCreationException {
                if (!(source instanceof OntGraphDocumentSource)) {
                    IRI iri = source.getDocumentIRI();
                    if (iri != null) {
                        Node id = NodeFactory.createURI(iri.getIRIString());
                        if (dg.containsGraph(id)) {
                            LOGGER.warn("Ontology {} is already present in dataset", id);
                            return manager.addOntology(dg.getGraph(id), config);
                        } else {
                            documents.add(iri);
                        }
                    }
                }
                return super.loadOntology(builder, manager, source, config);
            }
        };
        OntologyFactory.Builder builder = new OntologyBuilderImpl() {
            @Override
            public Graph createDataGraph() {
                Node id = null;
                if (!documents.isEmpty()) {
                    IRI iri = documents.remove(0);
                    id = NodeFactory.createURI(iri.getIRIString());
                    if (dg.containsGraph(id)) {
                        throw new OntApiException.IllegalState("Ontology with iri " + iri + " already exists in dataset.");
                    }
                }
                if (id == null) {
                    id = NodeFactory.createBlankNode();
                }
                LOGGER.debug("Create graph with id {}", id);
                return dg.getGraph(id);
            }
        };

        OntologyFactory of = loader.asOntologyFactory(builder);
        return new OntologyManagerImpl(df, of, getRWLock(ds));
    }

    public static ReadWriteLock getRWLock(Dataset ds) {
        return cache.computeIfAbsent(Objects.requireNonNull(ds), TransactionReadWriteLock::new);
    }
}
