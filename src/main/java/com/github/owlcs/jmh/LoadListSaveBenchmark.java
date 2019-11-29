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
import com.github.owlcs.ontapi.OntologyManager;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;
import org.semanticweb.owlapi.io.OWLOntologyDocumentSource;
import org.semanticweb.owlapi.model.OWLDocumentFormat;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyManager;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.concurrent.TimeUnit;

/**
 * Created by @ssz on 15.05.2019.
 */
@State(Scope.Group)
public class LoadListSaveBenchmark {

    @SuppressWarnings("unused")
    @Param({
            "PIZZA",
            "FAMILY",
            "GALEN",
            "PS",
            "HP",
            "TTO",
            "GO",
    })
    private TestData data;
    private OWLOntologyDocumentSource source;
    private OWLDocumentFormat format;

    @Setup(Level.Trial)
    public void doSetup() {
        source = data.getDocumentSource();
        format = data.getDocumentFormat();
        System.out.println("DO SETUP. Source=" + source.getDocumentIRI());
    }

    @TearDown(Level.Trial)
    public void doTearDown() {
        source = null;
        format = null;
        System.out.println("DO TEAR DOWN");
    }

    @Benchmark
    @BenchmarkMode(Mode.Throughput)
    @OutputTimeUnit(TimeUnit.MINUTES)
    @Group("ONT_withTransformations")
    public void testLoadListSave_ONTAPI(Blackhole blackhole) throws Exception {
        testLoadListSave(com.github.owlcs.ontapi.OntManagers.createONT(), blackhole);
    }

    @Benchmark
    @BenchmarkMode(Mode.Throughput)
    @OutputTimeUnit(TimeUnit.MINUTES)
    @Group("ONT_withoutTransformations")
    public void testLoadListSave_ONTAPI_NO_Transforms(Blackhole blackhole) throws Exception {
        OntologyManager m = com.github.owlcs.ontapi.OntManagers.createONT();
        m.getOntologyConfigurator().setPerformTransformation(false);
        testLoadListSave(m, blackhole);
    }

    @Benchmark
    @BenchmarkMode(Mode.Throughput)
    @OutputTimeUnit(TimeUnit.MINUTES)
    @Group("OWL")
    public void testLoadListSave_OWLAPI(Blackhole blackhole) throws Exception {
        testLoadListSave(org.semanticweb.owlapi.apibinding.OWLManager.createOWLOntologyManager(), blackhole);
    }

    private void testLoadListSave(OWLOntologyManager manager, Blackhole blackhole) throws Exception {
        OWLOntology o = manager.loadOntologyFromOntologyDocument(source);
        blackhole.consume(o.axioms().count());
        o.saveOntology(format, createOut(blackhole));
    }

    private PrintStream createOut(Blackhole bh) {
        return new PrintStream(new OutputStream() {
            @Override
            public void write(int b) {
                bh.consume(b);
            }
        });
    }

}
