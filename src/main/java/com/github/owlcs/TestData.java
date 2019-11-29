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

import com.github.owlcs.ontapi.OntFormat;
import org.semanticweb.owlapi.io.FileDocumentSource;
import org.semanticweb.owlapi.io.OWLOntologyDocumentSource;
import org.semanticweb.owlapi.model.OWLDocumentFormat;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Created by @ssz on 15.05.2019.
 */
public enum TestData {
    PIZZA("./src/main/resources/pizza.ttl"),
    FAMILY("./src/main/resources/family.ttl"),
    GALEN("./src/main/resources/galen.ttl"),
    HP("./src/main/resources/hp-no-imports.fss.ttl"),
    PS("./src/main/resources/psychology.ttl"),
    TTO("./src/main/resources/tto.rdf.ttl"),
    GO("./src/main/resources/go.owl.ttl"),
    ;
    private final Path file;
    private final OntFormat format;

    TestData(String file) {
        this(file, OntFormat.TURTLE);
    }

    TestData(String file, OntFormat format) {
        try {
            this.file = Paths.get(file).toRealPath();
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
        this.format = format;
    }

    public OWLOntologyDocumentSource getDocumentSource() {
        return new FileDocumentSource(file.toFile(), getDocumentFormat());
    }

    public OWLDocumentFormat getDocumentFormat() {
        return format.createOwlFormat();
    }

    public static TestData get(String name) {
        for (TestData t : values()) {
            if (t.name().equalsIgnoreCase(name)) return t;
        }
        throw new IllegalArgumentException("Can't find '" + name + "'");
    }
}
