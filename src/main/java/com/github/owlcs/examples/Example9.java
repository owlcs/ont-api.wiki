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

package com.github.owlcs.examples;

import com.github.owlcs.ontapi.OntManagers;
import com.github.owlcs.ontapi.OntologyManager;
import com.github.sszuev.jena.ontapi.OntSpecification;
import com.github.sszuev.jena.ontapi.model.OntModel;
import org.apache.jena.rdf.model.InfModel;
import org.apache.jena.vocabulary.RDFS;

public class Example9 {

    public static void main(String[] args) {
        String iri = "https://github.com/owlcs/ont-api";

        OntologyManager manager = OntManagers.createManager();

        // set ontology specification, see jena-owl2 for more details
        manager.getOntologyConfigurator().setSpecification(OntSpecification.OWL2_EL_MEM_RDFS_INF);

        OntModel om = manager.createGraphModel(iri);
        om.createOntClass(iri + "#A");

        // play with InfModel
        InfModel im = om.asInferenceModel();
        System.out.println(im.validate().isValid());
        im.getDeductionsModel().listStatements().forEach(System.out::println);
        System.out.println("=".repeat(42));
        om.statements(null, RDFS.subClassOf, null).forEach(System.out::println);
    }
}
