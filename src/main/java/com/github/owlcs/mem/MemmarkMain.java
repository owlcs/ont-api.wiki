/*
 * This file is part of the ONT API.
 * The contents of this file are subject to the LGPL License, Version 3.0.
 * Copyright (c) 2020, The University of Manchester, owl.cs group.
 *
 * This program is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License for more details.
 * You should have received a copy of the GNU General Public License along with this program.  If not, see http://www.gnu.org/licenses/.
 *
 * Alternatively, the contents of this file may be used under the terms of the Apache License, Version 2.0 in which case, the provisions of the Apache License Version 2.0 are applicable instead of those above.
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in compliance with the License. You may obtain a copy of the License at http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the specific language governing permissions and limitations under the License.
 */

package com.github.owlcs.mem;

import com.github.owlcs.AxiomsInfo;
import com.github.owlcs.GraphInfo;
import com.github.owlcs.TestData;
import com.github.owlcs.ToolsRunner;
import com.github.owlcs.ontapi.OntGraphUtils;
import com.github.owlcs.ontapi.OntologyManager;
import com.github.owlcs.ontapi.config.OntConfig;
import com.github.owlcs.tdb.TDBManagers;
import org.apache.commons.lang3.StringUtils;
import org.apache.jena.graph.Graph;
import org.apache.jena.mem.GraphMem;
import org.semanticweb.owlapi.io.OWLOntologyDocumentSource;
import org.semanticweb.owlapi.model.OWLOntologyManager;

import java.io.PrintStream;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * The main class to run memmarks for {@link TestData test data}.
 * Example:
 * {@code $java -jar target\benchmarks.jar -mem=true -mem.iter=5 -mem.data=PS -mem.graph=true -mem.tdb=true > out\output.txt}
 * <p>
 * Created by @szz on 17.09.2019.
 *
 * @see ToolsRunner
 */
@SuppressWarnings("WeakerAccess")
public class MemmarkMain {
    // 150 iterations ~ 4h
    public static final int DEFAULT_ITERATIONS_NUMBER = 150;
    /**
     * Optional, the default value: {@link #DEFAULT_ITERATIONS_NUMBER}
     */
    public static final String ITER_KEY = "-mem.iter";
    /**
     * Optional, the default value: {@link TestData#values()}
     */
    public static final String DATA_KEY = "-mem.data";
    /**
     * Optional, the default value {@code false}:
     */
    public static final String WITH_GRAPH_KEY = "-mem.graph";
    /**
     * Optional, the default value {@code false}:
     */
    public static final String WITH_TDB_KEY = "-mem.tdb";

    /**
     * @param args a program inputs
     */
    public static void main(String... args) {
        runAll(args);
    }

    /**
     * Runs tests sequentially.
     * Each test is in its separate process.
     * Accepts three arguments:
     * <ul>
     *     <li>{@link #ITER_KEY -mem.iter} to specify number of iterations,
     *     the default value is {@link #DEFAULT_ITERATIONS_NUMBER}</li>
     *     <li>{@link #DATA_KEY -mem.data} to specify test data, as separators can be used {@code ;} or {@code ,}:
     *     {@code -mem.data=PS,PIZZA}</li>
     *     <li>{@link #WITH_GRAPH_KEY} - to debug</li>
     * </ul>
     *
     * @param args an {@code Array} with arguments, e.g.: {@code {"-mem.iter=5", "-mem.data=PS,PIZZA"}}
     */
    public static void runAll(String... args) {
        int num = getIterArg(args);
        Collection<TestData> data = getDataArg(args);
        boolean withGraph = withGraph(args);
        boolean withTDB = withTDB(args);
        System.out.println();
        System.out.println("Memorymark");
        int pid = MemCollector.getCurrentProcessID();
        System.out.println("# The program pid: " + pid);
        System.out.println("# Iterations: " + num);
        System.out.println("# Test data: " + data);
        Duration d = WithDuration.exec(() -> runAll(System.out, data, num, withGraph, withTDB)).getDuration();
        System.out.println();
        System.out.println("# Run complete. Total time: " + UnitOfMeasure.toHumanTime(d));
        System.out.println();
    }

    private static int getIterArg(String... args) {
        String res = parseArgs(ITER_KEY, false, args);
        return res == null ? DEFAULT_ITERATIONS_NUMBER : Integer.parseInt(res);
    }

    private static Collection<TestData> getDataArg(String... args) {
        String res = parseArgs(DATA_KEY, false, args);
        if (res == null) {
            return Arrays.asList(TestData.values());
        }
        return Arrays.stream(res.split("[;,]\\s*")).map(TestData::get).distinct().collect(Collectors.toList());
    }

    private static boolean withGraph(String... args) {
        String res = parseArgs(WITH_GRAPH_KEY, false, args);
        return Boolean.parseBoolean(res);
    }

    private static boolean withTDB(String... args) {
        String res = parseArgs(WITH_TDB_KEY, false, args);
        return Boolean.parseBoolean(res);
    }

    public static void runAll(PrintStream out,
                              Collection<TestData> data,
                              int num,
                              boolean withGraph,
                              boolean withTDB) {
        for (TestData d : data) {
            collectProcessesStats(out, d, Mode.OWLAPI, num);
            collectProcessesStats(out, d, Mode.ONTAPI, num);
            if (withGraph) {
                collectProcessesStats(out, d, Mode.GRAPH, num);
            }
            if (withTDB) {
                collectProcessesStats(out, d, Mode.ONTAPI_WITH_TDB, num);
            }
        }
    }

    public static String runProcess(TestData data, Mode mode) {
        return ProcessUtils.exec(LoadProcess.createProcess(data, mode), 2);
    }

    private static void runProcess(TestData data,
                                   Mode mode,
                                   List<Long> memory,
                                   List<Double> duration) {
        WithDuration<String> res = WithDuration.exec(() -> runProcess(data, mode));
        long before = parseLong(res.getResult(), LoadProcess.OUT_BEFORE);
        long after = parseLong(res.getResult(), LoadProcess.OUT_AFTER);
        memory.add(after - before);
        duration.add(res.getDurationInSeconds());
    }

    @SuppressWarnings("SameParameterValue")
    private static void collectProcessesStats(PrintStream out, TestData data, Mode mode, int iterations) {
        List<Long> memory = new ArrayList<>();
        List<Double> durations = new ArrayList<>();
        for (int i = 0; i < iterations; i++) {
            runProcess(data, mode, memory, durations);
        }
        if (memory.size() != iterations) {
            throw new IllegalStateException("Wrong result list: " + memory);
        }
        if (durations.size() != iterations) {
            throw new IllegalStateException("Wrong result list: " + durations);
        }

        Average averageMem = Average.calculate(memory);
        Average averageDuration = Average.calculate(durations);
        out.println(format(data, mode, "Duration", averageDuration.format(UnitOfMeasure.Time.class)));
        out.println(format(data, mode, "Memory", averageMem.format(UnitOfMeasure.Size.class)));
    }


    @SuppressWarnings("SameParameterValue")
    private static String format(TestData data, Mode mode, String prefix, String value) {
        return String.format("[%s]%s%s%s",
                StringUtils.leftPad(data.name(), 6),
                StringUtils.rightPad("[" + mode.getLabel() + "]", 16),
                StringUtils.rightPad(prefix + ":", 42),
                value);
    }

    private static long parseLong(String res, String prefix) {
        String filter = LoadProcess.OUT_PREFIX + "[" + prefix.toUpperCase() + "]";
        return Arrays.stream(res.split("\n"))
                .filter(x -> x.startsWith(filter))
                .map(x -> x.split("\\s+")[1].replaceFirst("\\((\\d+)\\)", "$1"))
                .mapToLong(Long::parseLong)
                .findFirst().orElseThrow(() -> new IllegalStateException("Can't find " + prefix));
    }

    /**
     * Extracts the argument from the {@code array}.
     *
     * @param key      an argument key
     * @param required boolean, {@code true} if the argument is required
     * @param array    a program input, {@code Array}
     * @return String - value for a {@code key},
     * or {@code null} if {@code required} is {@code false} and {@code array} does not contain the desired argument
     */
    public static String parseArgs(String key, boolean required, String... array) {
        List<String> args = Arrays.stream(array)
                .flatMap(s -> s.contains("=") ? Arrays.stream(s.split("=")) : Stream.of(s))
                .collect(Collectors.toList());
        if (args.isEmpty()) {
            if (required)
                throw new IllegalArgumentException("No args specified.");
            return null;
        }
        if (args.size() % 2 != 0) {
            throw new IllegalArgumentException("Odd number of arguments: " + args);
        }
        if (!key.startsWith("-")) {
            key = "-" + key;
        }
        for (int i = 0; i < args.size(); i = i + 2) {
            String k = args.get(i).trim();
            String v = args.get(i + 1);
            if (k.equalsIgnoreCase(key)) {
                return v.trim().toUpperCase();
            }
        }
        if (required)
            throw new IllegalArgumentException("Can't find value for key '" + key + "' : " + args);
        return null;
    }

    /**
     * Input parameter.
     */
    public enum Mode {
        GRAPH("RawGraph"),
        ONTAPI("ONT-API"),
        ONTAPI_WITH_TDB("ONT-API-TDB"),
        OWLAPI("OWL-API"),
        ;
        private final String label;

        Mode(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    /**
     * The main class of program to run as separated process.
     * It loads an ontology and lists its axioms,
     * and also prints to the standard output (stdout) the program's memory consumption before and after process.
     */
    @SuppressWarnings("WeakerAccess")
    public static class LoadProcess {
        public static final String DATA_KEY = "-mem.data";
        public static final String MODE_KEY = "-mem.mode";

        public static final String OUT_PREFIX = ":::";
        public static final String OUT_BEFORE = "before";
        public static final String OUT_AFTER = "after";

        public static ProcessBuilder createProcess(TestData data, Mode mode) {
            return ProcessUtils.createForJavaClass(LoadProcess.class,
                    DATA_KEY, data.name(), MODE_KEY, mode.name());
        }

        public static void main(String... args) throws Exception {
            testLoad(args);
        }

        @SuppressWarnings("SameParameterValue")
        private static void print(PrintStream out, Object prefix, Object value) {
            out.println(OUT_PREFIX + StringUtils.rightPad("[" + String.valueOf(prefix).toUpperCase() + "]::", 42)
                    + " (" + value + ")");
        }

        private static void print(Object prefix, Object value) {
            print(System.out, prefix, value);
        }

        public static void testLoad(String... args) throws Exception {
            TestData data = getTestData(args);
            OWLOntologyDocumentSource src = data.getDocumentSource();
            Mode mode = getMode(args);
            print(data, mode);
            int pid = MemCollector.getCurrentProcessID();
            print("PID", pid);
            MemCollector mem = MemCollector.getMemCollector();
            print(OUT_BEFORE, mem.getUsedBytes(pid));

            long actual;
            long expected;
            String name;
            if (Mode.GRAPH.equals(mode)) {
                Graph graph = new GraphMem();
                OntGraphUtils.readGraph(graph, src, new OntConfig().buildLoaderConfiguration());
                actual = graph.size();
                expected = GraphInfo.get(data);
                name = "triples";
            } else {
                actual = createOWLManager(mode).loadOntologyFromOntologyDocument(src).getAxiomCount();
                expected = AxiomsInfo.get(data, Mode.OWLAPI.equals(mode));
                name = "axioms";
            }

            print(OUT_AFTER, mem.getUsedBytes(pid));
            print(name, actual);
            if (expected > 0 && actual != expected) {
                throw new AssertionError("Wrong " + name + " count for " + data + ": " + actual +
                        " (while expected: " + expected + ")");
            }
        }

        private static OWLOntologyManager createOWLManager(Mode mode) {
            switch (mode) {
                case OWLAPI:
                    return org.semanticweb.owlapi.apibinding.OWLManager.createOWLOntologyManager();
                case ONTAPI_WITH_TDB:
                    return configure(TDBManagers.createTDB2OntologyManager());
                case ONTAPI:
                    return configure(com.github.owlcs.ontapi.OntManagers.createONT());
                default:
                    throw new IllegalArgumentException("Illegal mode: " + mode);
            }
        }

        private static OntologyManager configure(OntologyManager m) {
            m.getOntologyConfigurator().setPerformTransformation(false);
            return m;
        }

        private static TestData getTestData(String... args) {
            return TestData.valueOf(parseArgs(DATA_KEY, true, args));
        }

        private static Mode getMode(String... args) {
            return Mode.valueOf(parseArgs(MODE_KEY, true, args));
        }

    }

}
