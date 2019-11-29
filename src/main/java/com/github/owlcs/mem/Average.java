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

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.Objects;

/**
 * A helper to collect an average/error pair.
 * Created by @ssz on 17.09.2019.
 */
@SuppressWarnings("WeakerAccess")
public final class Average {
    private static final Logger LOGGER = LoggerFactory.getLogger(Average.class);
    private static final String ERROR_SYMBOL = "±";
    private final double av;
    private final double err;

    private Average(double av, double err) {
        this.av = av;
        this.err = err;
    }

    /**
     * Calculates an arithmetical mean and its standard deviation for the given collection.
     *
     * @param data {@code Collection} with {@link Number}s, not {@code null}, not empty, cannot contain {@code null}s
     * @return {@link Average}
     */
    public static Average calculate(Collection<? extends Number> data) {
        if (data.isEmpty())
            throw new IllegalArgumentException("Empty data");
        if (data.size() == 1) {
            LOGGER.warn("Singleton is specified: " + data);
            return new Average(data.iterator().next().doubleValue(), 0.);
        }
        double av = data.stream().peek(x -> Objects.requireNonNull(x, "Null element: " + data))
                .mapToDouble(Number::doubleValue)
                .average().orElseThrow(IllegalStateException::new);
        double sum = data.stream().mapToDouble(x -> Math.pow(x.doubleValue() - av, 2)).sum();
        double err = Math.pow(sum / data.size(), 0.5);
        return new Average(av, err);
    }

    /**
     * Represents this {@link Average} as a {@code String} according to the given {@link UnitOfMeasure}.
     *
     * @param type {@code Class}-type of unit
     * @return {@code String}
     */
    public String format(Class<? extends UnitOfMeasure> type) {
        UnitOfMeasure unit = UnitOfMeasure.find(av, type);
        String av = unit.format(this.av, 2, true);
        String err = unit.format(this.err, 2, false);
        return StringUtils.rightPad(av, 10) + ERROR_SYMBOL + StringUtils.leftPad(err, 10);
    }

}
