/*
 * This file is part of the ONT API.
 * The contents of this file are subject to the LGPL License, Version 3.0.
 * Copyright (c) 2020, owl.cs group.
 *
 * This program is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License for more details.
 * You should have received a copy of the GNU General Public License along with this program.  If not, see http://www.gnu.org/licenses/.
 *
 * Alternatively, the contents of this file may be used under the terms of the Apache License, Version 2.0 in which case, the provisions of the Apache License Version 2.0 are applicable instead of those above.
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in compliance with the License. You may obtain a copy of the License at http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the specific language governing permissions and limitations under the License.
 */

package com.github.owlcs.examples;

import com.github.owlcs.ontapi.OntManagers;
import com.github.owlcs.ontapi.Ontology;
import com.github.owlcs.ontapi.OntologyManager;
import org.apache.jena.graph.Triple;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.*;
import org.semanticweb.owlapi.model.parameters.OntologyCopy;

/**
 * <b>Coping ontology from OWL-API-impl to ONT-API</b>
 * <p>
 * Note: starting the release {@code 1.4.1} the possibility to move (the parameter {@link OntologyCopy#MOVE}) is disabled.
 * For moving use the copy-remove operations sequence.
 * The main reason for this is simple:
 * we can't guarantee the same instance when a native {@code OWLOntology} implementation instance is specified
 * (see <a href='https://github.com/owlcs/ont-api/issues/74'>#74</a>).
 * <p>
 * Created by @ssz on 29.05.2019.
 */
public class Example6 {

    public static void main(String... args) throws OWLOntologyCreationException {
        String uri = "http://ex.com";
        // Get native OWL-API-impl manager through OWL-API-apibinding.
        // Note that in ONT-API there is an alternative way: OntManagers.createOWL()
        OWLOntologyManager owlManager = OWLManager.createOWLOntologyManager();
        // Get ONT-API manager:
        OntologyManager ontManager = OntManagers.createManager();

        // Create pure OWL-ontology (no graph inside):
        OWLOntology owlOntology = owlManager.createOntology(IRI.create(uri));
        // Add single axiom (class-assertion):
        OWLDataFactory df = ontManager.getOWLDataFactory();
        OWLAxiom classAssertion = df.getOWLClassAssertionAxiom(
                df.getOWLClass(IRI.create(uri + "#", "clazz")),
                df.getOWLNamedIndividual(IRI.create(uri + "#", "individual")));
        owlOntology.add(classAssertion);
        // Copy from OWL- to ONT-Manager.
        // This will produce an OWL-ontology (Ontology) with a jena Graph inside:
        Ontology ontOntology = ontManager.copyOntology(owlOntology, OntologyCopy.DEEP);
        // Print all triples from the inner graph:
        ontOntology.asGraphModel().getGraph().find(Triple.ANY).forEachRemaining(System.out::println);
        // Print all axioms:
        ontOntology.axioms().forEach(System.out::println);
    }
}
