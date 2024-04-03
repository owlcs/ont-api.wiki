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

import com.github.owlcs.ontapi.OntFormat;
import com.github.owlcs.ontapi.OntManagers;
import com.github.owlcs.ontapi.OntologyManager;
import com.github.sszuev.jena.ontapi.OntModelFactory;
import com.github.sszuev.jena.ontapi.model.OntIndividual;
import com.github.sszuev.jena.ontapi.model.OntModel;

/**
 * <b>ONT-API RDF Model interface</b>
 * <p>
 * Created by @ssz on 29.05.2019.
 */
public class Example2 {

    public static void main(String... args) {
        // getting manager:
        OntologyManager manager = OntManagers.createManager();

        // creating a graph ontology:
        OntModel model = manager.createGraphModel("http://example.com");
        // add version iri:
        model.getID().setVersionIRI("http://example.com/1.0");
        // add some annotations to the ontology header
        model.getID().addComment("this is an example ontology", "fr");
        // add some ns-prefixes (including standard):
        model.setNsPrefixes(OntModelFactory.STANDARD).setNsPrefix("test", "http://example.com#");

        // adding several individuals (both named and anonymous):
        OntIndividual named = model.getOWLThing().createIndividual("http://example.com#individual");
        OntIndividual anonymous = model.getOWLNothing().createIndividual();

        // add disjoint individuals axiom assertion:
        model.createDifferentIndividuals(named, anonymous);

        // add annotation to anonymous individual declaration:
        anonymous.addComment("this is an anonymous individual");

        // print result as turtle to stdout:
        model.write(System.out, OntFormat.TURTLE.getID());
    }
}
