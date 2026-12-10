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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import org.junit.jupiter.api.Test;

class ConstantsTest {

    @Test
    void characterConstantsHaveExpectedValues() {
        assertEquals('\\', Constants.BACKSLASH);
        assertEquals('\b', Constants.BACKSPACE);
        assertEquals('#', Constants.COMMENT);
        assertEquals('\r', Constants.CR);
        assertEquals('\f', Constants.FF);
        assertEquals('\n', Constants.LF);
        assertEquals('|', Constants.PIPE);
        assertEquals(' ', Constants.SP);
        assertEquals('\t', Constants.TAB);
        assertEquals(30, Constants.RS);
        assertEquals(31, Constants.US);
    }

    @Test
    void stringConstantsHaveExpectedValues() {
        assertEquals(",", Constants.COMMA);
        assertEquals("\r\n", Constants.CRLF);
        assertEquals("", Constants.EMPTY);
        assertEquals("\\N", Constants.SQL_NULL_STRING);
        assertEquals(" ", Constants.LINE_SEPARATOR);
        assertEquals("\u0085", Constants.NEXT_LINE);
        assertEquals(" ", Constants.PARAGRAPH_SEPARATOR);
        assertEquals(Character.valueOf('"'), Constants.DOUBLE_QUOTE_CHAR);
    }

    @Test
    void emptyStringArrayIsEmpty() {
        assertArrayEquals(new String[0], Constants.EMPTY_STRING_ARRAY);
    }

    @Test
    void undefinedMarkerIsNegativeTwo() {
        assertEquals(-2, Constants.UNDEFINED);
    }

    @Test
    void constructorIsPrivate() throws Exception {
        final Constructor<Constants> constructor = Constants.class.getDeclaredConstructor();
        assertTrue(Modifier.isPrivate(constructor.getModifiers()));
        constructor.setAccessible(true);
        assertNotNull(constructor.newInstance());
    }
}
