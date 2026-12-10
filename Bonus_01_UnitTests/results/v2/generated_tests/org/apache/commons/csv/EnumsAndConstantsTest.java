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

class EnumsAndConstantsTest {

    @Test
    void quoteModeValues() {
        assertArrayEquals(new QuoteMode[] {QuoteMode.ALL, QuoteMode.ALL_NON_NULL, QuoteMode.MINIMAL, QuoteMode.NON_NUMERIC, QuoteMode.NONE},
                QuoteMode.values());
        assertEquals(QuoteMode.NON_NUMERIC, QuoteMode.valueOf("NON_NUMERIC"));
        assertThrows(IllegalArgumentException.class, () -> QuoteMode.valueOf("nope"));
    }

    @Test
    void duplicateHeaderModeValues() {
        assertArrayEquals(new DuplicateHeaderMode[] {DuplicateHeaderMode.ALLOW_ALL, DuplicateHeaderMode.ALLOW_EMPTY, DuplicateHeaderMode.DISALLOW},
                DuplicateHeaderMode.values());
        assertEquals(DuplicateHeaderMode.DISALLOW, DuplicateHeaderMode.valueOf("DISALLOW"));
    }

    @Test
    void constants() {
        assertEquals('\\', Constants.BACKSLASH);
        assertEquals('\b', Constants.BACKSPACE);
        assertEquals(",", Constants.COMMA);
        assertEquals('#', Constants.COMMENT);
        assertEquals('\r', Constants.CR);
        assertEquals("\r\n", Constants.CRLF);
        assertEquals(Character.valueOf('"'), Constants.DOUBLE_QUOTE_CHAR);
        assertEquals("", Constants.EMPTY);
        assertEquals(0, Constants.EMPTY_STRING_ARRAY.length);
        assertEquals('\f', Constants.FF);
        assertEquals('\n', Constants.LF);
        assertEquals(" ", Constants.LINE_SEPARATOR);
        assertEquals("\u0085", Constants.NEXT_LINE);
        assertEquals(" ", Constants.PARAGRAPH_SEPARATOR);
        assertEquals('|', Constants.PIPE);
        assertEquals(30, Constants.RS);
        assertEquals(' ', Constants.SP);
        assertEquals("\\N", Constants.SQL_NULL_STRING);
        assertEquals('\t', Constants.TAB);
        assertEquals(-2, Constants.UNDEFINED);
        assertEquals(31, Constants.US);
    }
}
