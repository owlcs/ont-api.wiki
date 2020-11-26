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
import org.apache.jena.ontology.OntModel;
import org.apache.jena.ontology.OntModelSpec;
import org.apache.jena.rdf.model.ModelFactory;
import org.semanticweb.owlapi.model.parameters.Imports;

/**
 * <b>OntModel, passing a Graph as it is</b>
 * <p>
 * Created by @ssz on 29.05.2019.
 */
public class Example7 {

    public static void main(String... args) {
        // Jena ONT-Model API
        OntModelSpec spec = OntModelSpec.OWL_DL_MEM;
        OntModel o1 = ModelFactory.createOntologyModel(spec);
        OntModel o2 = ModelFactory.createOntologyModel(spec);
        o1.createOntology("http://test.com/1/v1")
                .addImport(o2.createOntology("http://test.com/2"));
        o1.addSubModel(o2);
        o1.createOntology("http://test.com/1/v2");
        o1.createClass("http://test.com#clazz1");
        o2.createClass("http://test.com#clazz2");

        // Pass to ONT-API
        OntologyManager manager = OntManagers.createManager();
        Ontology ontology = manager.addOntology(o1.getGraph());

        // expected: two class-declarations:
        ontology.axioms(Imports.INCLUDED).forEach(System.out::println);
        // expected: <http://test.com/1/v1>
        System.out.println(ontology.getOntologyID());
        // expected: 2
        System.out.println(manager.ontologies().count());
    }
}
