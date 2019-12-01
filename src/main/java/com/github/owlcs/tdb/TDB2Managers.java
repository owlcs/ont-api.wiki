package com.github.owlcs.tdb;

import com.github.owlcs.ontapi.*;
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

public class TDB2Managers {
    public static String STORE_LOCATION = "tdb2store";

    private static final Logger LOGGER = LoggerFactory.getLogger(TDB2Managers.class);

    private static Map<Dataset, ReadWriteLock> cache = new ConcurrentHashMap<>();

    public static OntologyManager createOntologyManager() {
        return createOntologyManager(STORE_LOCATION);
    }

    public static OntologyManager createOntologyManager(String location) {
        return createOntologyManager(TDB2Factory.connectDataset(location));
    }

    public static OntologyManager createOntologyManager(Dataset ds) {
        DataFactory df = OntManagers.ONTAPIProfile.DEFAULT_DATA_FACTORY;
        DatasetGraph dg = ds.asDatasetGraph();
        LOGGER.info("Dataset Graphs: {}", DSUtils.getGraphIds(ds));
        List<IRI> documents = new ArrayList<>();
        OntologyFactory.Loader loader = new OntologyLoaderImpl(new OWLFactoryWrapper()) {

            @Override
            public OntologyModel loadOntology(OntologyCreator builder,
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
            public Graph createGraph() {
                Node id = null;
                if (documents.size() > 0) {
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
