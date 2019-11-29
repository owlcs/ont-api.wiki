/*
 * This file is part of the ONT API.
 * The contents of this file are subject to the LGPL License, Version 3.0.
 * Copyright (c) 2019, The University of Manchester, owl.cs group.
 *
 * This program is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License for more details.
 * You should have received a copy of the GNU General Public License along with this program.  If not, see http://www.gnu.org/licenses/.
 *
 * Alternatively, the contents of this file may be used under the terms of the Apache License, Version 2.0 in which case, the provisions of the Apache License Version 2.0 are applicable instead of those above.
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in compliance with the License. You may obtain a copy of the License at http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the specific language governing permissions and limitations under the License.
 */

package com.github.owlcs.jmh;

import com.github.owlcs.TestData;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;
import org.semanticweb.owlapi.io.OWLOntologyDocumentSource;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyManager;

import java.util.concurrent.TimeUnit;

/**
 * Created by @ssz on 15.05.2019.
 */
@State(Scope.Group)
public class ListAxiomsBenchmark {

    @Param({
            "PIZZA_ONT",
            "FAMILY_ONT",
            "GALEN_ONT",
            "PS_ONT",
            "HP_ONT",
            "TTO_ONT",
            "GO_ONT",

            "PIZZA_OWL",
            "FAMILY_OWL",
            "GALEN_OWL",
            "PS_OWL",
            "HP_OWL",
            "TTO_OWL",
            "GO_OWL",
    })
    private ListTestData data;
    private OWLOntology ontology;

    @Setup(Level.Trial)
    public void doSetup() throws Exception {
        OWLOntologyDocumentSource source = data.data.getDocumentSource();
        OWLOntologyManager m;
        if (data.isONT) {
            m = com.github.owlcs.ontapi.OntManagers.createONT();
        } else {
            m = org.semanticweb.owlapi.apibinding.OWLManager.createOWLOntologyManager();
        }
        ontology = m.loadOntologyFromOntologyDocument(source);
        System.out.println("DO SETUP. Source=" + source);
    }

    @TearDown(Level.Trial)
    public void doTearDown() {
        ontology = null;
        System.out.println("DO TEAR DOWN");
    }

    @Benchmark
    @BenchmarkMode(Mode.Throughput)
    @OutputTimeUnit(TimeUnit.MINUTES)
    @Group("listAxioms")
    public void testListAxioms(Blackhole blackhole) throws Exception {
        testList(blackhole);
    }

    private void testList(Blackhole h) throws Exception {
        ontology.axioms().forEach(h::consume);
    }

    public enum ListTestData {
        PIZZA_ONT(TestData.PIZZA, true),
        PIZZA_OWL(TestData.PIZZA, false),

        FAMILY_ONT(TestData.FAMILY, true),
        FAMILY_OWL(TestData.FAMILY, false),

        GALEN_ONT(TestData.GALEN, true),
        GALEN_OWL(TestData.GALEN, false),

        HP_ONT(TestData.HP, true),
        HP_OWL(TestData.HP, false),

        PS_ONT(TestData.PS, true),
        PS_OWL(TestData.PS, false),

        TTO_ONT(TestData.TTO, true),
        TTO_OWL(TestData.TTO, false),

        GO_ONT(TestData.GO, true),
        GO_OWL(TestData.GO, false),

        ;
        private final boolean isONT;
        private final TestData data;

        ListTestData(TestData data, boolean b) {
            this.data = data;
            this.isONT = b;
        }
    }
}
