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

import java.io.PrintStream;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * A helper to execute a process and get its {@link Duration}.
 * <p>
 * Created by @szz on 17.09.2019.
 */
@SuppressWarnings({"WeakerAccess", "unused"})
public final class WithDuration<R> {
    private final Duration duration;
    private final R result;

    private WithDuration(Duration duration, R result) {
        this.duration = duration;
        this.result = result;
    }

    public static <R> WithDuration<R> exec(Supplier<R> process) {
        Instant s = Instant.now();
        R res = process.get();
        Instant e = Instant.now();
        return new WithDuration<>(Duration.between(s, e), res);
    }

    public static WithDuration<Void> exec(Runnable process) {
        Instant s = Instant.now();
        process.run();
        Instant e = Instant.now();
        return new WithDuration<>(Duration.between(s, e), null);
    }

    public Duration getDuration() {
        return duration;
    }

    public R getResult() {
        return result;
    }

    public double getDurationInSeconds() {
        return (double) duration.getSeconds() + duration.getNano() / 1_000_000_000d;
    }

    public double getDurationInUnit(TimeUnit unit) {
        double res = getDurationInSeconds();
        return res / UnitOfMeasure.Time.find(unit).getBase();
    }

    public String getDurationAsString() {
        double res = getDurationInSeconds();
        return UnitOfMeasure.findTimeUnit(res).format(res, 2, true);
    }

    @SuppressWarnings("SameParameterValue")
    public void debug(PrintStream out) {
        out.println("-----");
        out.println(result);
        out.println("Duration: " + getDurationAsString());
    }

}
