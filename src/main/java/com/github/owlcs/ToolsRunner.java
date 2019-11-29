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

import com.github.owlcs.mem.MemmarkMain;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Application runner both for JMH and Memory tests.
 * By default (if no {@code mem}-options are given) the memory tests are disabled, so only benchmarks are running.
 * To enable memmarks use the program options {@link #MEM_TESTS_MARKER -mem} or {@link #ONLY_MEM_TESTS_MARKER -mem=true}.
 * The last option is to run memmarks only, ignoring benchmarks.
 * Also, any of the options {@link MemmarkMain#DATA_KEY -mem.data}
 * or {@link MemmarkMain#ITER_KEY -mem.iter} witl enable memmarks.
 * <p>
 * Created by @szz on 17.09.2019.
 *
 * @see org.openjdk.jmh.Main
 * @see MemmarkMain
 */
public class ToolsRunner {
    private static final String MEM_TESTS_MARKER = "-mem";
    private static final String ONLY_MEM_TESTS_MARKER = "-mem=true";

    public static void main(String... args) throws Exception {
        List<String> benchmarks = new ArrayList<>();
        List<String> memmarks = new ArrayList<>();
        Arrays.stream(args).forEach(arg -> {
            if (arg.startsWith(MEM_TESTS_MARKER)) {
                memmarks.add(arg);
            } else {
                benchmarks.add(arg);
            }
        });
        boolean onlyMem = memmarks.remove(ONLY_MEM_TESTS_MARKER);
        boolean withMem = (memmarks.remove(MEM_TESTS_MARKER) || !memmarks.isEmpty()) && !onlyMem;

        if (withMem) {
            System.out.println("Run benchmarks and memory tests (memmarks) together.");
        } else if (onlyMem) {
            System.out.println("Run memmarks.");
        } else {
            System.out.println("Run benchmarks.");
        }
        if (!onlyMem) {
            org.openjdk.jmh.Main.main(benchmarks.toArray(new String[0]));
        }
        if (withMem || onlyMem) {
            MemmarkMain.main(memmarks.toArray(new String[0]));
        }
    }
}
