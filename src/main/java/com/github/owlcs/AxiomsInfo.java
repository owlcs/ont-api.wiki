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

/**
 * Axioms counts.
 * To validate correctness.
 *
 * @see TestData
 */
public enum AxiomsInfo {
    PIZZA(945),
    FAMILY(2_845),
    GALEN(96_463),
    HP(143_855),
    PS(38_872),
    /**
     * The TTO data differs in annotation assertion:
     * ONT-API reports two {@link org.semanticweb.owlapi.model.AxiomType#ANNOTATION_ASSERTION annotation assertions}:
     * {@code oboInOwl:hasRelatedSynonym obo:TTO_1005645 "Synodontis membranaceus"}
     * and {@code oboInOwl:hasRelatedSynonym obo:TTO_1006537 "Squalus cinereus"} with two annotations each,
     * while OWL-API splits these two axioms on four: for each annotation.
     * <p>
     * These behaviours can be synchronized using the option
     * {@link com.github.owlcs.ontapi.config.AxiomsSettings#isSplitAxiomAnnotations()}.
     */
    TTO(336_291, 336_294),
    GO(556_475),
    ;
    private final int axiomsONT;
    private final int axiomsOWL;

    AxiomsInfo(int axioms) {
        this(axioms, axioms);
    }

    AxiomsInfo(int ont, int owl) {
        this.axiomsONT = ont;
        this.axiomsOWL = owl;
    }

    public static int get(TestData value, boolean owl) {
        for (AxiomsInfo d : AxiomsInfo.values()) {
            if (d.name().equals(value.name()))
                return owl ? d.axiomsOWL : d.axiomsONT;
        }
        return -1;
    }
}
