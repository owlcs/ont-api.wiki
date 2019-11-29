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

package com.github.owlcs.mem;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Collection of utilities to work with {@link Process}.
 * Created by @szz on 17.09.2019.
 */
@SuppressWarnings({"WeakerAccess"})
public class ProcessUtils {
    private static final Logger LOGGER = LoggerFactory.getLogger(ProcessUtils.class);
    private static final int DEFAULT_TIMEOUT_IN_MINUTES = 3;

    /**
     * Gets the memory usage in bytes for the specified process ({@code pid})
     * using the command {@code TASKLIST /fi "PID eq pid"}.
     *
     * @param pid process id, a positive int
     * @return long (bytes)
     */
    public static long getMemBytesUsingWindowsTaskList(int pid) {
        String cmd = String.format("tasklist /fi \"PID eq %d\"", pid);
        String out = executeWindowsCMD(cmd, DEFAULT_TIMEOUT_IN_MINUTES);
        try {
            // todo: a possible issue with encoding
            String[] lines = out.split("\n");
            String res = lines[lines.length - 1].split("\\s+")[4].replaceAll("[^\\d]", "");
            return Long.parseLong(res) * 1024;
        } catch (Exception e) {
            throw new ProcessException("Unable to parse '" + out + "'", e);
        }
    }

    /**
     * Gets the memory usage in bytes for the specified process ({@code pid})
     * using the command {@code WMIC PROCESS WHERE processid=pid get WorkingSetSize"}.
     *
     * @param pid process id, a positive int
     * @return long (bytes)
     */
    public static long getMemBytesUsingWindowsWMIC(int pid) {
        String cmd = String.format("WMIC PROCESS WHERE processid=%d get WorkingSetSize", pid);
        String out = executeWindowsCMD(cmd, DEFAULT_TIMEOUT_IN_MINUTES);
        try {
            String res = out.split("\n+")[1].trim();
            return Long.parseLong(res);
        } catch (Exception e) {
            throw new ProcessException("Unable to parse '" + out + "'", e);
        }
    }

    /**
     * Creates a {@link ProcessBuilder} for the specified windows command (cmd).
     *
     * @param cmd String , not {@code null}
     * @return {@link ProcessBuilder}
     */
    public static ProcessBuilder createForWindowsCMD(String cmd) {
        return new ProcessBuilder()
                .command("cmd.exe", "/c", cmd)
                .directory(Paths.get(System.getProperty("user.home")).toFile())
                .redirectErrorStream(true);
    }

    /**
     * Creates a {@link ProcessBuilder} for the specified java class.
     *
     * @param main {@link Class} the main class (must have the method {@code main(String[])}).
     * @param args an {@code Array} of program arguments, not {@code null}
     * @return {@link ProcessBuilder}
     */
    public static ProcessBuilder createForJavaClass(Class main, String... args) {
        Stream<String> cmd = Stream.concat(Stream.of(
                String.format("%s%sbin%sjava", System.getProperty("java.home"), File.separator, File.separator),
                "-Dfile.encoding=" + StandardCharsets.UTF_8,
                "-cp", System.getProperty("java.class.path"),
                main.getName()), Arrays.stream(args));
        return new ProcessBuilder(cmd.collect(Collectors.toList()));
    }

    /**
     * Executes the windows {@code cmd} with the given timeout (in minutes), returning an output as a {@code String}.
     *
     * @param cmd     String, the command
     * @param minutes int (a negative for unlimited process)
     * @return String
     */
    public static String executeWindowsCMD(String cmd, long minutes) {
        if (minutes < 0) {
            minutes = Integer.MAX_VALUE;
        }
        ProcessBuilder builder = createForWindowsCMD(cmd);
        return exec(builder, minutes);
    }

    /**
     * Executes the given process (as a {@link ProcessBuilder}) with timeout in minutes,
     * returning a program output as a {@code String}.
     *
     * @param builder {@link ProcessBuilder}
     * @param minutes int
     * @return String
     */
    public static String exec(ProcessBuilder builder, long minutes) {
        return executeProcess(builder, r -> r.lines().collect(Collectors.joining("\n")),
                StandardCharsets.UTF_8, minutes, TimeUnit.MINUTES);
    }

    /**
     * The generic method to execute a {@link Process}.
     *
     * @param builder {@link ProcessBuilder}
     * @param parser  a {@code Function} to handle the program's out,
     *                it accepts {@link BufferedReader} and returns {@link R}
     * @param charset {@link Charset} - encoding for reader
     * @param timeout the maximum time to wait
     * @param unit    the time unit of the {@code timeout} argument
     * @param <R>     anything
     * @return {@link R}
     * @throws ProcessException in case something is wrong
     */
    public static <R> R executeProcess(ProcessBuilder builder,
                                       Function<BufferedReader, R> parser,
                                       Charset charset,
                                       long timeout,
                                       TimeUnit unit) throws ProcessException {
        Process ps;
        try {
            ps = builder.start();
        } catch (IOException e) {
            throw new ProcessException("Unable to start process <" + asCommand(builder) + ">", e);
        }
        try {
            R res;
            ExecutorService executor = Executors.newFixedThreadPool(1);
            Future<List<String>> err = executor.submit(() -> {
                try (InputStream is = ps.getErrorStream();
                     BufferedReader reader = new BufferedReader(new InputStreamReader(is, charset))) {
                    return reader.lines().collect(Collectors.toList());
                }
            });
            executor.shutdown();
            try (InputStream is = ps.getInputStream();
                 BufferedReader reader = new BufferedReader(new InputStreamReader(is, charset))) {
                res = parser.apply(reader);
            }
            if (!ps.waitFor(timeout, unit)) {
                ps.destroyForcibly().waitFor();
            }
            List<String> errors = err.get(timeout, unit);
            if (!errors.isEmpty()) {
                if (LOGGER.isDebugEnabled()) {
                    if (res != null) {
                        Arrays.stream(String.valueOf(res).split("\n")).forEach(e -> LOGGER.debug(">>{}", e));
                    }
                    errors.forEach(e -> LOGGER.debug(">{}", e));
                    LOGGER.debug(">{}", ps.exitValue());
                }
                throw new ProcessException("Error in process output",
                        buildExceptionFromListStrings(errors, ProcessException::new));
            }
            if (ps.exitValue() != 0) {
                throw new ProcessException("Exit code: " + ps.exitValue());
            }
            return res;
        } catch (Exception e) {
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("Error when running process", e);
            }
            throw unwrap(e);
        }
    }

    /**
     * Represents the {@link ProcessBuilder} as a string.
     *
     * @param builder {@link ProcessBuilder}
     * @return String
     */
    public static String asCommand(ProcessBuilder builder) {
        return builder.command().stream()
                .map(s -> s.contains(" ") ? "\"" + s + "\"" : s).collect(Collectors.joining(" "));
    }

    private static ProcessException unwrap(Exception exception) {
        Throwable cause;
        return exception instanceof ProcessException ?
                (ProcessException) exception :
                (cause = exception.getCause()) instanceof ProcessException ?
                        (ProcessException) cause :
                        new ProcessException(exception);
    }

    private static <E extends Exception> E buildExceptionFromListStrings(List<String> lines,
                                                                         Function<String, E> generator) {
        E res = generator.apply(lines.get(0).replaceFirst("[^:]+:\\s", ""));
        StackTraceElement[] stack = new StackTraceElement[lines.size() - 1];
        for (int i = 1; i < lines.size(); i++) {
            // example: 'at com.github.owlcs.udpipe.adapter.ModelFactory.path(ModelFactory.java:45)'
            String line = lines.get(i);
            String fullMethod = line.replaceFirst("^\\tat\\s", "").replaceFirst("\\(.+", "");
            String className = fullMethod.replaceFirst("^(.+)\\.[^.]+", "$1");
            String methodName = fullMethod.replace(className + ".", "");
            String file = line.replaceFirst(".+\\(([^:]+)(:\\d+)?\\)$", "$1");
            int num = line.matches(".+:\\d+\\)") ? Integer.parseInt(line.replaceFirst(".*:(\\d+)\\)$", "$1")) : -1;
            stack[i - 1] = new StackTraceElement(className, methodName, file, num);
        }
        res.setStackTrace(stack);
        return res;
    }

    /**
     * An exception which may be thrown by the static methods from this class.
     */
    public static class ProcessException extends RuntimeException {
        public ProcessException(String message) {
            super(message);
        }

        public ProcessException(String message, Throwable cause) {
            super(message, cause);
        }

        public ProcessException(Throwable cause) {
            super(cause);
        }
    }
}
