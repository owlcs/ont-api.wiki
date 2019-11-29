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

package com.github.owlcs;

import com.github.owlcs.mem.UnitOfMeasure;
import org.apache.commons.lang3.StringUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * An utility intended to help analyze the reports (that are located inside {@code out} directory).
 * <p>
 * Created by @ssz on 19.09.2019.
 */
public class CompareReports {

    private static final Charset DEFAULT_REPORT_CHARSET = Charset.forName("windows-1251");

    public static void main(String... args) {
        String left;
        String right;
        if (args.length != 0) {
            left = args[0];
            right = args[1];
        } else {
            // the last two releases:
            left = "OWLv5111vsONTv141.LLS&LA.04062019.txt";
            right = "OWLv5111vsONTv142.LLS&LA.05082019.txt";
        }
        System.out.println(left + "  vs  " + right);
        Path lp = resolve(left);
        Path rp = resolve(right);
        System.out.println();
        comparators(lp, rp).forEach(x -> x.printCompare(System.out));
    }

    private static Stream<BaseComparator> comparators(Path left, Path right) {
        return Stream.of(new LAReportComparator(left, right)
                , new LLSReportComparator(left, right)
                , new MEMReportComparator(left, right));
    }

    private static Path resolve(String file) {
        try {
            return Paths.get("out").toAbsolutePath().resolve(file).toRealPath();
        } catch (IOException e) {
            throw new IllegalArgumentException("Can't find file: " + file, e);
        }
    }

    /**
     * Base interface to describe reports.
     */
    public interface Report {

        String name();

        List<Record> getRecords();

        default boolean isEmpty() {
            return getRecords().isEmpty();
        }

        default Stream<Record> lines() {
            return getRecords().stream();
        }

        default Stream<Record> lines(TestData data) {
            return lines().filter(x -> x.getGroup().equals(data.name()));
        }

        interface Record {
            String OWL_API_TYPE = "OWL";
            String ONT_API_TYPE = "ONT";

            String getDefinition();

            /**
             * The {@link TestData} name.
             *
             * @return name of group
             * @see TestData
             */
            String getGroup();

            String getMethod();

            double getValue();

            double getError();

            /**
             * @return {@code true} if record is about OWL-API benchmark/memorymark
             */
            default boolean isOWL() {
                return OWL_API_TYPE.equals(getDefinition());
            }

            /**
             * @return {@code true} if record is about ONT-API benchmark/memorymark
             */
            default boolean isONT() {
                return ONT_API_TYPE.equals(getDefinition());
            }

            default String debug() {
                return String.format("[%s](%s)(%s)%s [+/-] %s",
                        getGroup(), getDefinition(), getMethod(), getValue(), getError());
            }
        }
    }

    /**
     * The base interface to compare reports.
     */
    @SuppressWarnings("WeakerAccess")
    public abstract static class BaseComparator {
        static final String OK = "ok";
        static final String LESS = "<";
        static final String GREATER = ">";
        static final String EQUAL = "=";
        static final String UNKNOWN_LESS = "~<";
        static final String UNKNOWN_GREATER = "~>";
        static final String UNKNOWN = "~";
        private static final int FIRST_COL = 15;
        private static final int SECOND_COL = 20;
        private static final int THIRD_COL = 20;
        private static final int LAST_COL = 5;
        private static final String SEPARATOR = "\t\t\t";

        private final Report left;
        private final Report right;
        private final String name;

        protected BaseComparator(String name, Function<Path, ? extends Report> provider, Path left, Path right) {
            this(name, provider.apply(left), provider.apply(right));
        }

        protected BaseComparator(String name, Report left, Report right) {
            this.name = Objects.requireNonNull(name);
            this.left = Objects.requireNonNull(left);
            this.right = Objects.requireNonNull(right);
        }

        protected static String fromDouble(double d) {
            return String.format(Locale.ENGLISH, "%.3f", d);
        }

        protected static Report.Record getLine(Collection<Report.Record> lines,
                                               Predicate<Report.Record> test) {
            List<Report.Record> res = lines.stream().filter(test).collect(Collectors.toList());
            if (res.size() != 1) {
                throw new IllegalStateException("Wrong lines: " + lines);
            }
            return res.get(0);
        }

        /**
         * Prints result to specified output.
         *
         * @param out {@link PrintStream}
         */
        @SuppressWarnings("SameParameterValue")
        public void printCompare(PrintStream out) {
            if (testCompare(out)) {
                Arrays.stream(TestData.values()).map(this::printDiff).forEach(out::println);
            }
            out.println();
        }

        private String printDiff(TestData data) {
            Res leftRes = parseRes(left, data);
            Res rightRes = parseRes(right, data);
            String symbol = getResult(leftRes, rightRes);
            return String.format("%s%s%s%s%s%s%s"
                    , StringUtils.rightPad("[" + data + "]", FIRST_COL)
                    , SEPARATOR
                    , StringUtils.rightPad(leftRes.print(), SECOND_COL)
                    , SEPARATOR
                    , StringUtils.rightPad(rightRes.print(), THIRD_COL)
                    , SEPARATOR
                    , StringUtils.leftPad(symbol, LAST_COL));
        }

        abstract Res parseRes(Report report, TestData data);

        /**
         * Compares two {@link Res} and returns the result as string.
         * If it is {@link #OK} then nothing worry about.
         *
         * @param left  {@link Res}
         * @param right {@link Res}
         * @return String
         */
        abstract String getResult(Res left, Res right);

        boolean testCompare(PrintStream out) {
            if (left.isEmpty() && right.isEmpty()) {
                out.println("No " + name + " reports.");
                return false;
            }
            if (left.isEmpty()) {
                out.println("No " + name + " in the left report (" + left.name() + ").");
                return false;
            }
            if (right.isEmpty()) {
                out.println("No " + name + " in the right report (" + right.name() + ").");
                return false;
            }
            out.println(name + ":");
            return true;
        }

        /**
         * The container for results.
         */
        abstract static class Res {
            abstract String print();

            static double round(double v) {
                return UnitOfMeasure.FormatUtils.round(v, 3);
            }
        }
    }

    @SuppressWarnings("WeakerAccess")
    public static class SimpleReportComparator extends BaseComparator {

        public SimpleReportComparator(String name, Function<Path, Report> provider, Path left, Path right) {
            super(name, provider, left, right);
        }

        @Override
        Res parseRes(Report report, TestData data) {
            List<Report.Record> lines = report.lines(data).collect(Collectors.toList());
            Report.Record base = getLine(lines, Report.Record::isOWL);
            Report.Record res = getLine(lines, Report.Record::isONT);
            return new ResImpl(res.getValue() / base.getValue());
        }

        @Override
        String getResult(Res left, Res right) {
            double a = ((ResImpl) left).data();
            double b = ((ResImpl) right).data();
            if (a < b) {
                return LESS;
            }
            if (a > b) {
                return GREATER;
            }
            return UNKNOWN;
        }

        protected static final class ResImpl extends Res {
            private final double data;

            private ResImpl(double data) {
                this.data = data;
            }

            double data() {
                return round(data);
            }

            @Override
            String print() {
                return fromDouble(data);
            }
        }
    }

    private static class LLSReportComparator extends BaseComparator {
        private static final Function<Path, LLSBenchmarkReportImpl> REPORT_PROVIDER = LLSBenchmarkReportImpl::new;

        LLSReportComparator(Path left, Path right) {
            super("LLS benchmark", REPORT_PROVIDER, left, right);
        }

        @Override
        Res parseRes(Report report, TestData data) {
            List<Report.Record> lines = report.lines(data).collect(Collectors.toList());
            Report.Record base = getLine(lines, Report.Record::isOWL);
            Report.Record withTR = getLine(lines, x -> x.getMethod().equals("withTransformations"));
            Report.Record withoutTR = getLine(lines, x -> x.getMethod().equals("withoutTransformations"));
            return new ResImpl(withTR.getValue() / base.getValue(), withoutTR.getValue() / base.getValue());
        }

        @Override
        String getResult(Res left, Res right) {
            double a_withTR = ((ResImpl) left).withTR();
            double a_withoutTR = ((ResImpl) left).withoutTR();
            double b_withTR = ((ResImpl) right).withTR();
            double b_withoutTR = ((ResImpl) right).withoutTR();
            double a_average = ((ResImpl) left).average();
            double b_average = ((ResImpl) right).average();

            if (a_withTR < b_withTR && a_withoutTR < b_withoutTR) {
                return OK;
            }
            if (a_withTR > b_withTR && a_withoutTR > b_withoutTR) {
                return GREATER;
            }
            if (a_withTR == b_withTR && a_withoutTR == b_withoutTR) {
                return EQUAL;
            }
            if (a_average < b_average) {
                return UNKNOWN_LESS;
            }
            if (a_average > b_average) {
                return UNKNOWN_GREATER;
            }
            return UNKNOWN;
        }

        private static final class ResImpl extends Res {
            private final double withTR;
            private final double withoutTR;
            private final double average;

            private ResImpl(double withTR, double withoutTR) {
                this.withTR = withTR;
                this.withoutTR = withoutTR;
                this.average = (withTR + withoutTR) / 2;
            }

            double withTR() {
                return round(withTR);
            }

            double withoutTR() {
                return round(withoutTR);
            }

            double average() {
                return round(average);
            }

            @Override
            String print() {
                return String.format("%s  %s  (%s)", fromDouble(withoutTR), fromDouble(withTR), fromDouble(average));
            }
        }
    }

    private static class LAReportComparator extends SimpleReportComparator {
        LAReportComparator(Path left, Path right) {
            super("LA benchmark", LABenchmarkReportImpl::new, left, right);
        }

        @Override
        String getResult(Res left, Res right) {
            ResImpl a = (ResImpl) left;
            ResImpl b = (ResImpl) right;
            if (a.data < b.data) {
                return OK; // new (right) data has more opts per sec
            }
            if (a.data > b.data) {
                return GREATER;
            }
            return UNKNOWN;
        }
    }

    private static class MEMReportComparator extends SimpleReportComparator {

        MEMReportComparator(Path left, Path right) {
            super("Memmark", MEMReportImpl::new, left, right);
        }

        @Override
        String getResult(Res left, Res right) {
            ResImpl a = (ResImpl) left;
            ResImpl b = (ResImpl) right;
            if (a.data < b.data) {
                return LESS;
            }
            if (a.data > b.data) {
                return OK; // new (right) data consumes less memory
            }
            return UNKNOWN;
        }
    }

    private static class LLSBenchmarkReportImpl extends BaseReportImpl {

        private LLSBenchmarkReportImpl(Path file) {
            super(file, DEFAULT_REPORT_CHARSET,
                    s -> s.startsWith("Benchmark"),
                    s -> s == null || s.isEmpty(),
                    s -> s.startsWith("LoadListSaveBenchmark."));
        }

        @Override
        protected Record parseLine(String s) {
            String[] source = s.split("\\s+");
            String type;
            if (source[0].contains(".OWL")) {
                type = Record.OWL_API_TYPE;
            } else if (source[0].contains(".ONT")) {
                type = Record.ONT_API_TYPE;
            } else {
                type = source[0];
            }
            String group = source[1];
            String method = source[0].replaceFirst(".+_", "");
            double value = BaseReportImpl.toDouble(source[4]);
            double error = BaseReportImpl.toDouble(source[6]);
            return new LineImpl(type, group, method, value, error);
        }
    }

    private static class LABenchmarkReportImpl extends BaseReportImpl {

        private LABenchmarkReportImpl(Path file) {
            super(file, DEFAULT_REPORT_CHARSET,
                    s -> s.startsWith("Benchmark"),
                    s -> s == null || s.isEmpty(),
                    s -> s.startsWith("ListAxiomsBenchmark."));
        }

        @Override
        protected Record parseLine(String s) {
            String[] source = s.split("\\s+");
            String type;
            if (source[1].contains("OWL")) {
                type = Record.OWL_API_TYPE;
            } else if (source[1].contains("ONT")) {
                type = Record.ONT_API_TYPE;
            } else {
                type = source[1];
            }
            String group = source[1].replaceFirst("^([A-Z]+)_.*", "$1");
            double value = BaseReportImpl.toDouble(source[4]);
            double error = BaseReportImpl.toDouble(source[6]);
            return new LineImpl(type, group, null, value, error);
        }
    }

    private static class MEMReportImpl extends BaseMemoryReportImpl {
        private MEMReportImpl(Path file) {
            super(file, s -> !s.startsWith("#") && s.contains("Memory:"));
        }
    }

    private static class BaseMemoryReportImpl extends BaseReportImpl {

        private BaseMemoryReportImpl(Path file, Predicate<String> testLine) {
            super(file, DEFAULT_REPORT_CHARSET,
                    s -> s.startsWith("Memorymark"),
                    s -> s == null || s.isEmpty(),
                    testLine);
        }

        private static List<String> toArray(String txt) {
            return Arrays.stream(txt.replace("[", " ").replace("]", " ").split("\\s+"))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
        }

        @Override
        protected LineImpl parseLine(String line) {
            List<String> source = toArray(line);
            String type = source.get(1);
            if (type.contains("OWL-API")) {
                type = Record.OWL_API_TYPE;
            } else if (type.contains("ONT-API")) {
                type = Record.ONT_API_TYPE;
            }

            String group = source.get(0).replaceFirst("^([A-Z]+)].*", "$1");
            String method = source.get(2).replaceFirst(":$", "");
            UnitOfMeasure base;
            if ("Memory".equals(method)) {
                base = UnitOfMeasure.Size.MEGABYTE;
            } else if ("Duration".equals(method)) {
                base = UnitOfMeasure.Time.SECOND;
            } else {
                throw new IllegalStateException("Can't parse method for string '" + line + "'");
            }

            String value = source.get(3).replaceAll("^(\\d+[(.|,)\\d+]*)[A-Za-z]+$", "$1");
            String symbol = source.get(3).replaceAll("^\\d+[(.|,)\\d+]*([A-Za-z]+)$", "$1");
            String error = source.get(5);

            double v = BaseReportImpl.toDouble(value);
            double e = BaseReportImpl.toDouble(error);
            if (!base.is(symbol)) {
                UnitOfMeasure u = UnitOfMeasure.of(base.getClass(), symbol);
                double factor = u.getBase() / base.getBase();
                v = v * factor;
                e = e * factor;
            }

            return new LineImpl(type, group, method, v, e);
        }
    }

    @SuppressWarnings("WeakerAccess")
    public abstract static class BaseReportImpl implements Report {

        private final Path file;
        private final Charset ch;
        private final Predicate<String> start;
        private final Predicate<String> end;
        private final Predicate<String> line;
        private List<Record> report;

        protected BaseReportImpl(Path file,
                                 Charset ch,
                                 Predicate<String> start,
                                 Predicate<String> end,
                                 Predicate<String> line) {
            this.file = Objects.requireNonNull(file);
            this.ch = Objects.requireNonNull(ch);
            this.start = Objects.requireNonNull(start);
            this.end = Objects.requireNonNull(end);
            this.line = Objects.requireNonNull(line);
        }

        protected static double toDouble(String s) {
            try {
                return Double.parseDouble(s);
            } catch (NumberFormatException e1) {
                try {
                    return UnitOfMeasure.FormatUtils.parse(s, 3);
                } catch (IllegalArgumentException e2) {
                    e2.addSuppressed(e1);
                    throw e2;
                }
            }
        }

        @Override
        public String name() {
            return file.getFileName().toString();
        }

        @Override
        public List<Record> getRecords() {
            return report == null ? report = loadReport() : report;
        }

        private List<Record> loadReport() {
            ArrayList<Record> res = new ArrayList<>();
            try (BufferedReader r = Files.newBufferedReader(file, ch)) {
                boolean found = false;
                String line;
                while ((line = r.readLine()) != null) {
                    if (found && end.test(line)) {
                        break;
                    }
                    if (found && this.line.test(line)) {
                        res.add(parseLine(line));
                    }
                    if (!found && start.test(line)) {
                        found = true;
                    }
                }
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
            res.trimToSize();
            return res;
        }

        /**
         * Creates a {@link Record} with data for the given line.
         *
         * @param s text, the row
         * @return {@link Record}
         */
        protected abstract Record parseLine(String s);

        @SuppressWarnings("WeakerAccess")
        protected static class LineImpl implements Record {
            private final String definition;
            private final String group;
            private final String method;
            private final double value;
            private final double error;

            protected LineImpl(String definition, String group, String method, double value, double error) {
                this.definition = definition;
                this.group = group;
                this.method = method;
                this.value = value;
                this.error = error;
            }

            @Override
            public String getDefinition() {
                return definition;
            }

            @Override
            public String getGroup() {
                return group;
            }

            @Override
            public String getMethod() {
                return method;
            }

            @Override
            public double getValue() {
                return value;
            }

            @Override
            public double getError() {
                return error;
            }

            @Override
            public String toString() {
                return debug();
            }
        }
    }

}
