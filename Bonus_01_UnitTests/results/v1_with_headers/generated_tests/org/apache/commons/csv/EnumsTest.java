/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.commons.csv;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class EnumsTest {

    @Test
    void duplicateHeaderModeValues() {
        assertArrayEquals(new DuplicateHeaderMode[] {DuplicateHeaderMode.ALLOW_ALL, DuplicateHeaderMode.ALLOW_EMPTY, DuplicateHeaderMode.DISALLOW},
                DuplicateHeaderMode.values());
        for (final DuplicateHeaderMode m : DuplicateHeaderMode.values()) {
            assertEquals(m, DuplicateHeaderMode.valueOf(m.name()));
        }
        assertThrows(IllegalArgumentException.class, () -> DuplicateHeaderMode.valueOf("NOPE"));
    }

    @Test
    void quoteModeValues() {
        assertArrayEquals(new QuoteMode[] {QuoteMode.ALL, QuoteMode.ALL_NON_NULL, QuoteMode.MINIMAL, QuoteMode.NON_NUMERIC, QuoteMode.NONE},
                QuoteMode.values());
        for (final QuoteMode m : QuoteMode.values()) {
            assertEquals(m, QuoteMode.valueOf(m.name()));
        }
        assertThrows(IllegalArgumentException.class, () -> QuoteMode.valueOf("NOPE"));
    }
}
