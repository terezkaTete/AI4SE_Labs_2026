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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

class CSVRecordTest {

    enum Col {
        A, B, C, MISSING
    }

    private static CSVRecord record(final String input, final CSVFormat format) throws IOException {
        final CSVParser p = CSVParser.parse(input, format);
        return p.nextRecord();
    }

    private static final CSVFormat HEADER = CSVFormat.DEFAULT.builder().setHeader("A", "B", "C").get();

    @Test
    void indexedAccess() throws IOException {
        final CSVRecord r = record("x,y,z", CSVFormat.DEFAULT);
        assertEquals("x", r.get(0));
        assertEquals("z", r.get(2));
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> r.get(3));
        assertEquals(3, r.size());
        assertArrayEquals(new String[] {"x", "y", "z"}, r.values());
        assertEquals(Arrays.asList("x", "y", "z"), r.toList());
        assertEquals("[x, y, z]", r.stream().collect(java.util.stream.Collectors.toList()).toString());
    }

    @Test
    void namedAccess() throws IOException {
        final CSVRecord r = record("1,2,3", HEADER);
        assertEquals("1", r.get("A"));
        assertEquals("3", r.get("C"));
        assertEquals("2", r.get(Col.B));
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> r.get("nope"));
        assertEquals("Mapping for nope not found, expected one of [A, B, C]", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> r.get((String) null));
        assertThrows(IllegalArgumentException.class, () -> r.get(Col.MISSING));
        assertThrows(IllegalArgumentException.class, () -> r.get((Enum<?>) null));
    }

    @Test
    void namedAccessWithoutHeader() throws IOException {
        final CSVRecord r = record("1,2", CSVFormat.DEFAULT);
        final IllegalStateException e = assertThrows(IllegalStateException.class, () -> r.get("A"));
        assertEquals("No header mapping was specified, the record values can't be accessed by name", e.getMessage());
    }

    @Test
    void namedAccessShortRecord() throws IOException {
        final CSVRecord r = record("1", HEADER);
        assertEquals("1", r.get("A"));
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> r.get("C"));
        assertEquals("Index for header 'C' is 2 but CSVRecord only has 1 values!", e.getMessage());
    }

    @Test
    void consistency() throws IOException {
        assertTrue(record("1,2,3", HEADER).isConsistent());
        assertFalse(record("1,2", HEADER).isConsistent());
        assertFalse(record("1,2,3,4", HEADER).isConsistent());
        assertTrue(record("1,2", CSVFormat.DEFAULT).isConsistent());
    }

    @Test
    void isMappedAndIsSet() throws IOException {
        final CSVRecord r = record("1,2", HEADER);
        assertTrue(r.isMapped("A"));
        assertTrue(r.isMapped("C"));
        assertFalse(r.isMapped("Z"));
        assertFalse(r.isMapped(null));
        assertTrue(r.isSet("B"));
        assertFalse(r.isSet("C"));
        assertFalse(r.isSet("Z"));
        assertTrue(r.isSet(0));
        assertTrue(r.isSet(1));
        assertFalse(r.isSet(2));
        assertFalse(r.isSet(-1));
        final CSVRecord plain = record("1", CSVFormat.DEFAULT);
        assertFalse(plain.isMapped("A"));
        assertFalse(plain.isSet("A"));
    }

    @Test
    void toMapAndPutIn() throws IOException {
        final CSVRecord r = record("1,2,3", HEADER);
        final Map<String, String> expected = new LinkedHashMap<>();
        expected.put("A", "1");
        expected.put("B", "2");
        expected.put("C", "3");
        assertEquals(expected, r.toMap());
        final Map<String, String> target = new TreeMap<>();
        target.put("pre", "x");
        assertSame(target, r.putIn(target));
        assertEquals(4, target.size());
        assertEquals("x", target.get("pre"));
        final CSVRecord shortRec = record("1", HEADER);
        assertEquals(Collections.singletonMap("A", "1"), shortRec.toMap());
        final Map<String, String> untouched = new HashMap<>();
        assertSame(untouched, record("1", CSVFormat.DEFAULT).putIn(untouched));
        assertTrue(untouched.isEmpty());
    }

    @Test
    void commentAndPositions() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setCommentMarker('#').get();
        final CSVRecord r = record("#note\nx\n", f);
        assertEquals("note", r.getComment());
        assertTrue(r.hasComment());
        assertEquals(1, r.getRecordNumber());
        assertEquals(0, r.getCharacterPosition());
        assertEquals(0, r.getBytePosition());
        final CSVRecord r2 = record("x", CSVFormat.DEFAULT);
        assertNull(r2.getComment());
        assertFalse(r2.hasComment());
    }

    @Test
    void parserAccessor() throws IOException {
        final CSVParser p = CSVParser.parse("a", CSVFormat.DEFAULT);
        assertSame(p, p.nextRecord().getParser());
    }

    @Test
    void iterator() throws IOException {
        final CSVRecord r = record("a,b", CSVFormat.DEFAULT);
        final Iterator<String> it = r.iterator();
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void toStringFormat() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setCommentMarker('#').get();
        assertEquals("CSVRecord [comment='c', recordNumber=1, values=[a, b]]", record("#c\na,b", f).toString());
        assertEquals("CSVRecord [comment='null', recordNumber=1, values=[a]]", record("a", f).toString());
    }

    @Test
    void nullValuesArrayGivesEmpty() {
        final CSVRecord r = new CSVRecord(null, null, null, 4, 5, 6);
        assertEquals(0, r.size());
        assertEquals(4, r.getRecordNumber());
        assertEquals(5, r.getCharacterPosition());
        assertEquals(6, r.getBytePosition());
        assertTrue(r.isConsistent());
        assertNull(r.getParser());
        assertFalse(r.isMapped("x"));
    }
}
