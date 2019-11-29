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

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.time.Duration;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * A helper to represent unit of measure.
 * Currently it is only for time and memory size.
 * Created by @ssz on 18.09.2019.
 */
public interface UnitOfMeasure {

    /**
     * Finds the most suit unit -- the unit which is closest to the given value.
     *
     * @param value double in base units
     *              (either in {@link Time#SECOND} ot {@link Size#BYTE} -- depending on second parameter)
     * @param type  {@link Class} of impl (either {@link Time} or {@link Size})
     * @return {@link UnitOfMeasure}
     */
    static UnitOfMeasure find(double value, Class<? extends UnitOfMeasure> type) {
        if (type == Time.class) {
            return findTimeUnit(value);
        }
        if (type == Size.class) {
            return findSizeUnit(value);
        }
        throw new IllegalArgumentException();
    }

    /**
     * Finds the time unit which is the closest to the specified value.
     *
     * @param value double
     * @return {@link Time}
     */
    static Time findTimeUnit(double value) {
        return (Time) find(Time.values(), value);
    }

    /**
     * Finds the size unit which is the closest to the specified value.
     *
     * @param value double
     * @return {@link Size}
     */
    static Size findSizeUnit(double value) {
        return (Size) find(Size.values(), value);
    }

    /**
     * Selects the unit which is the closest to the specified value from the given collection.
     *
     * @param units an {@code Array} of {@link UnitOfMeasure}s
     * @param value double
     * @return {@link UnitOfMeasure}
     */
    static UnitOfMeasure find(UnitOfMeasure[] units, double value) {
        return Arrays.stream(units).filter(u -> u.greater(value)).findFirst().orElseThrow(IllegalStateException::new);
    }

    /**
     * Represents the {@link Duration} as a human readable string (i.e. {@code 22:00:22}).
     *
     * @param duration a positive {@link Duration}, not {@code null}
     * @return String
     */
    static String toHumanTime(Duration duration) {
        long seconds = duration.getSeconds();
        return String.format("%d:%02d:%02d", seconds / 3600, (seconds % 3600) / 60, seconds % 60);
    }

    /**
     * Finds {@link UnitOfMeasure} by the symbol.
     *
     * @param type   {@link Class} of impl (either {@link Time} or {@link Size})
     * @param symbol String
     * @return {@link UnitOfMeasure}
     */
    static UnitOfMeasure of(Class<? extends UnitOfMeasure> type, String symbol) {
        if (type == UnitOfMeasure.Time.class) {
            return UnitOfMeasure.Time.of(symbol);
        }
        if (type == UnitOfMeasure.Size.class) {
            return UnitOfMeasure.Size.of(symbol);
        }
        throw new UnsupportedOperationException("Unsupported type: " + type);
    }

    /**
     * Answers {@code true} iff the given number is greater then {@link #getBase() base}.
     *
     * @param value double
     * @return boolean
     */
    default boolean greater(double value) {
        return value > getBase();
    }

    /**
     * Gets symbol of unit. E.g. {@code m} - minutes, {@code b} - bytes.
     *
     * @return String
     */
    String getSymbol();

    /**
     * Gets base number of units.
     * For example, the base unit for {@link Time} is a second,
     * so for an {@link Time#HOUR} the return number is {@code 3600}.
     *
     * @return double
     */
    double getBase();

    /**
     * Answers {@code true} iff this unit corresponds to the given symbol.
     *
     * @param symbol String
     * @return boolean
     */
    default boolean is(String symbol) {
        return symbol != null && getSymbol().equalsIgnoreCase(symbol.trim());
    }

    /**
     * Transform the value to this unit base.
     *
     * @param value double
     * @return double
     */
    default double toUnit(double value) {
        return value / getBase();
    }

    /**
     * Returns the formatted {@code value}.
     *
     * @param value      double
     * @param num        the number of fraction digits (after dot)
     * @param withSymbol boolean, if {@code true} also prints an unity symbol (e.g. {@code 2.33mb})
     * @return String
     */
    default String format(double value, int num, boolean withSymbol) {
        String res = String.valueOf(FormatUtils.format(toUnit(value), num));
        if (withSymbol) {
            return res + getSymbol();
        }
        return res;
    }

    /**
     * Represents the time units.
     */
    enum Time implements UnitOfMeasure {
        HOUR(60 * 60, TimeUnit.HOURS, "h"),
        MINUTE(60, TimeUnit.MINUTES, "m"),
        SECOND(1, TimeUnit.SECONDS, "s"),
        MILLISECOND(1. / 1_000, TimeUnit.MILLISECONDS, "ms"),
        MICROSECOND(1. / 1_000 / 1_000, TimeUnit.MICROSECONDS, "µs"),
        ;

        private final double seconds;
        private final String symbol;
        private final TimeUnit unit;

        Time(double seconds, TimeUnit unit, String symbol) {
            this.seconds = seconds;
            this.symbol = symbol;
            this.unit = unit;
        }

        public static Time find(TimeUnit unit) {
            for (Time t : values()) {
                if (t.unit.equals(unit)) return t;
            }
            throw new UnsupportedOperationException("Unit: " + unit);
        }

        public static Time of(String symbol) {
            for (Time s : values()) {
                if (s.is(symbol)) return s;
            }
            throw new UnsupportedOperationException("Unknown symbol: " + symbol);
        }

        @Override
        public String getSymbol() {
            return symbol;
        }

        @Override
        public double getBase() {
            return seconds;
        }
    }

    /**
     * Represents the memory size units.
     */
    enum Size implements UnitOfMeasure {
        GIGABYTE(1024 * 1024 * 1024, "gb"),
        MEGABYTE(1024 * 1024, "mb"),
        KILOBYTE(1024, "kb"),
        BYTE(1, "b"),
        ;
        private final double bytes;
        private final String symbol;

        Size(double bytes, String symbol) {
            this.bytes = bytes;
            this.symbol = symbol;
        }

        public static Size of(String symbol) {
            for (Size s : values()) {
                if (s.is(symbol)) return s;
            }
            throw new UnsupportedOperationException("Unknown symbol: " + symbol);
        }

        @Override
        public String getSymbol() {
            return symbol;
        }

        @Override
        public double getBase() {
            return bytes;
        }
    }

    /**
     * Helper to format numbers.
     */
    class FormatUtils {
        private final static Map<Integer, DecimalFormat> FORMATS = new HashMap<>();

        /**
         * Creates {@link java.text.NumberFormat Number format} for default {@link java.util.Locale}.
         *
         * @param num int, fraction digits
         * @return {@link DecimalFormat}
         */
        private static DecimalFormat getFormat(int num) {
            return FORMATS.computeIfAbsent(num, n -> {
                DecimalFormat res = new DecimalFormat();
                res.applyPattern("0.000");
                res.setMinimumFractionDigits(n);
                res.setMaximumFractionDigits(n);
                res.setRoundingMode(RoundingMode.CEILING);
                return res;
            });
        }

        /**
         * Formats the number.
         *
         * @param res double
         * @param num int
         * @return String
         */
        public static String format(double res, int num) {
            return getFormat(num).format(res);
        }

        /**
         * Parses the number.
         *
         * @param res String
         * @param num int
         * @return double
         * @throws IllegalArgumentException if unparseable string is given
         */
        public static double parse(String res, int num) throws IllegalArgumentException {
            try {
                return getFormat(num).parse(res).doubleValue();
            } catch (ParseException e) {
                throw new IllegalArgumentException("Unable to parse the value '" + res + "'", e);
            }
        }

        /**
         * Rounds the number to the closest one but limited by the given fraction digits.
         *
         * @param res double
         * @param num the number of fraction digits
         * @return double, rounded to {@code num} digits
         */
        public static double round(double res, int num) {
            return parse(format(res, num), num);
        }
    }
}
