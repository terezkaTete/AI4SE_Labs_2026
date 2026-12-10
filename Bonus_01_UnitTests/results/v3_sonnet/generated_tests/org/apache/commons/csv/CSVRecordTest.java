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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

class CSVRecordTest {

    enum Col { A, B, C, MISSING }

    private static CSVRecord record(final String csv, final String... header) throws IOException {
        final CSVFormat f = header.length == 0 ? CSVFormat.DEFAULT : CSVFormat.DEFAULT.builder().setHeader(header).get();
        try (CSVParser p = CSVParser.parse(csv, f)) {
            return p.getRecords().get(0);
        }
    }

    @Test
    void basicAccessors() throws IOException {
        final CSVRecord r = record("x,y,z");
        assertEquals("x", r.get(0));
        assertEquals("z", r.get(2));
        assertEquals(3, r.size());
        assertArrayEquals(new String[] {"x", "y", "z"}, r.values());
        assertEquals(Arrays.asList("x", "y", "z"), r.toList());
        assertEquals(1, r.getRecordNumber());
        assertEquals(0, r.getCharacterPosition());
        assertNull(r.getComment());
        assertFalse(r.hasComment());
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> r.get(3));
        assertEquals(Arrays.asList("x", "y", "z"), r.stream().collect(java.util.stream.Collectors.toList()));
    }

    @Test
    void iteratorIteratesValues() throws IOException {
        final Iterator<String> it = record("x,y").iterator();
        assertEquals("x", it.next());
        assertEquals("y", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void getByName() throws IOException {
        final CSVRecord r = record("1,2,3", "A", "B", "C");
        assertEquals("2", r.get("B"));
        assertEquals("3", r.get(Col.C));
        assertEquals("1", r.get(Col.A));
        assertNotNull(r.getParser());
        assertEquals(Arrays.asList("A", "B", "C"), r.getParser().getHeaderNames());
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> r.get("nope"));
        assertEquals("Mapping for nope not found, expected one of [A, B, C]", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> r.get((String) null));
        assertThrows(IllegalArgumentException.class, () -> r.get((Enum<?>) null));
        assertThrows(IllegalArgumentException.class, () -> r.get(Col.MISSING));
    }

    @Test
    void getByNameWithoutHeader() throws IOException {
        final CSVRecord r = record("1,2");
        final IllegalStateException e = assertThrows(IllegalStateException.class, () -> r.get("A"));
        assertEquals("No header mapping was specified, the record values can't be accessed by name", e.getMessage());
    }

    @Test
    void getByNameShortRecord() throws IOException {
        final CSVRecord r = record("1", "A", "B");
        assertEquals("1", r.get("A"));
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> r.get("B"));
        assertEquals("Index for header 'B' is 1 but CSVRecord only has 1 values!", e.getMessage());
    }

    @Test
    void isMappedAndIsSet() throws IOException {
        final CSVRecord r = record("1", "A", "B");
        assertTrue(r.isMapped("A"));
        assertTrue(r.isMapped("B"));
        assertFalse(r.isMapped("C"));
        assertFalse(r.isMapped(null));
        assertTrue(r.isSet("A"));
        assertFalse(r.isSet("B"));
        assertFalse(r.isSet("C"));
        assertTrue(r.isSet(0));
        assertFalse(r.isSet(1));
        assertFalse(r.isSet(-1));
        final CSVRecord noHeader = record("1");
        assertFalse(noHeader.isMapped("A"));
        assertFalse(noHeader.isSet("A"));
    }

    @Test
    void isConsistent() throws IOException {
        assertTrue(record("1,2", "A", "B").isConsistent());
        assertFalse(record("1", "A", "B").isConsistent());
        assertFalse(record("1,2,3", "A", "B").isConsistent());
        assertTrue(record("1,2,3").isConsistent());
    }

    @Test
    void mapConversion() throws IOException {
        final CSVRecord r = record("1,2", "A", "B");
        final Map<String, String> expected = new LinkedHashMap<>();
        expected.put("A", "1");
        expected.put("B", "2");
        assertEquals(expected, r.toMap());
        final Map<String, String> target = new TreeMap<>();
        target.put("Z", "z");
        assertSame(target, r.putIn(target));
        assertEquals(3, target.size());
        assertEquals("1", target.get("A"));
        assertEquals("z", target.get("Z"));
        final CSVRecord shortRec = record("1", "A", "B");
        assertEquals(1, shortRec.toMap().size());
        assertEquals("1", shortRec.toMap().get("A"));
        final Map<String, String> m = new HashMap<>();
        assertSame(m, record("1").putIn(m));
        assertTrue(m.isEmpty());
        assertTrue(record("1").toMap().isEmpty());
    }

    @Test
    void commentsAndPositions() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setCommentMarker('#').get();
        try (CSVParser p = CSVParser.parse("#first\n#second\na,b\nc", f)) {
            final CSVRecord r = p.nextRecord();
            assertEquals("first\nsecond", r.getComment());
            assertTrue(r.hasComment());
            assertEquals(1, r.getRecordNumber());
            assertEquals(0, r.getCharacterPosition());
            final CSVRecord r2 = p.nextRecord();
            assertEquals(2, r2.getRecordNumber());
            assertEquals(19, r2.getCharacterPosition());
            assertNull(r2.getComment());
        }
    }

    @Test
    void bytePosition() throws IOException {
        try (CSVParser p = CSVParser.builder().setReader(new java.io.StringReader("a,b\né,c\n")).setCharset(java.nio.charset.StandardCharsets.UTF_8)
                .setTrackBytes(true).setFormat(CSVFormat.DEFAULT).get()) {
            final CSVRecord r1 = p.nextRecord();
            assertEquals(0, r1.getBytePosition());
            final CSVRecord r2 = p.nextRecord();
            assertEquals(4, r2.getBytePosition());
            assertEquals(4, r2.getCharacterPosition());
        }
    }

    @Test
    void toStringFormat() throws IOException {
        assertEquals("CSVRecord [comment='null', recordNumber=1, values=[a, b]]", record("a,b").toString());
    }

    @Test
    void nullValuesBecomeEmptyArray() {
        final CSVRecord r = new CSVRecord(null, null, "c", 7, 3, 4);
        assertEquals(0, r.size());
        assertEquals("c", r.getComment());
        assertEquals(7, r.getRecordNumber());
        assertEquals(3, r.getCharacterPosition());
        assertEquals(4, r.getBytePosition());
        assertNull(r.getParser());
        assertTrue(r.isConsistent());
        assertTrue(r.toList().isEmpty());
    }
}
