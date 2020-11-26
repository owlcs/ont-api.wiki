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
import org.apache.jena.rdf.model.Model;
import org.apache.jena.vocabulary.RDFS;
import org.semanticweb.owlapi.model.*;

/**
 * <b>OWL-API and Jena interfaces, overview</b>
 * <p>
 * Created by @ssz on 29.05.2019.
 */
public class Example1 {

    public static void main(String... args) throws OWLOntologyCreationException, OWLOntologyStorageException {
        // Getting manager:
        OWLOntologyManager manager = OntManagers.createManager();

        // ====================================
        // Interacting using OWL-API interface:
        // ====================================

        // Related data-factory:
        OWLDataFactory factory = manager.getOWLDataFactory();
        // Creating an ontology:
        OWLOntology ontology = manager.createOntology(IRI.create("first"));
        // Adding sub-class-of axiom:
        ontology.addAxiom(factory.getOWLSubClassOfAxiom(factory.getOWLClass("first-class"), factory.getOWLThing()));

        // =====================================
        // Interacting using jena-API interface:
        // =====================================
        Model model = ((Ontology) ontology).asGraphModel();
        model.createResource("second-class").addProperty(RDFS.subClassOf, model.createResource("first-class"));

        // =================
        // Printing results:
        // =================
        System.out.println("Ontology as Turtle:");
        ontology.saveOntology(System.out);
        System.out.println("\nList of owl-axioms:");
        ontology.axioms().forEach(System.out::println);
        System.out.println("\nAll jena-statements:");
        model.listStatements().forEachRemaining(System.out::println);
    }
}
