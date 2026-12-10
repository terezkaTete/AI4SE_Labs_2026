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
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

class CSVRecordTest {

    private enum Col {
        A, B, C, MISSING
    }

    private static CSVRecord headed(final String data) throws IOException {
        final CSVParser p = CSVParser.parse(data, CSVFormat.DEFAULT.builder().setHeader("A", "B", "C").setSkipHeaderRecord(true).get());
        return p.iterator().next();
    }

    private static CSVRecord plain(final String data) throws IOException {
        return CSVParser.parse(data, CSVFormat.DEFAULT).iterator().next();
    }

    @Test
    void constructorWithNullValuesGivesEmptyArray() {
        final CSVRecord r = new CSVRecord(null, null, null, 1, 0, 0);
        assertEquals(0, r.size());
        assertArrayEquals(new String[0], r.values());
    }

    @Test
    void basicAccessors() {
        final CSVRecord r = new CSVRecord(null, new String[] {"x", "y"}, "cmt", 7, 11, 13);
        assertEquals(7, r.getRecordNumber());
        assertEquals(11, r.getCharacterPosition());
        assertEquals(13, r.getBytePosition());
        assertEquals("cmt", r.getComment());
        assertTrue(r.hasComment());
        assertEquals(2, r.size());
        assertNull(r.getParser());
        assertEquals("x", r.get(0));
        assertEquals("y", r.get(1));
    }

    @Test
    void noCommentMeansNull() {
        final CSVRecord r = new CSVRecord(null, new String[] {"x"}, null, 1, 0, 0);
        assertNull(r.getComment());
        assertFalse(r.hasComment());
    }

    @Test
    void getByIndexOutOfRange() {
        final CSVRecord r = new CSVRecord(null, new String[] {"x"}, null, 1, 0, 0);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> r.get(1));
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> r.get(-1));
    }

    @Test
    void getByName() throws IOException {
        final CSVRecord r = headed("h\n1,2,3\n");
        assertEquals("1", r.get("A"));
        assertEquals("3", r.get("C"));
    }

    @Test
    void getByNameWithoutHeaderFails() throws IOException {
        final IllegalStateException e = assertThrows(IllegalStateException.class, () -> plain("a,b").get("A"));
        assertEquals("No header mapping was specified, the record values can't be accessed by name", e.getMessage());
        assertThrows(IllegalStateException.class, () -> new CSVRecord(null, new String[] {"a"}, null, 1, 0, 0).get("A"));
    }

    @Test
    void getByUnknownName() throws IOException {
        final CSVRecord r = headed("h\n1,2,3\n");
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> r.get("Z"));
        assertEquals("Mapping for Z not found, expected one of [A, B, C]", e.getMessage());
    }

    @Test
    void getByNullName() throws IOException {
        final CSVRecord r = headed("h\n1,2,3\n");
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> r.get((String) null));
        assertEquals("Mapping for null not found, expected one of [A, B, C]", e.getMessage());
    }

    @Test
    void getByNameWhenRecordIsShort() throws IOException {
        final CSVRecord r = headed("h\n1,2\n");
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> r.get("C"));
        assertEquals("Index for header 'C' is 2 but CSVRecord only has 2 values!", e.getMessage());
    }

    @Test
    void getByEnum() throws IOException {
        final CSVRecord r = headed("h\n1,2,3\n");
        assertEquals("2", r.get(Col.B));
        assertThrows(IllegalArgumentException.class, () -> r.get(Col.MISSING));
        assertThrows(IllegalArgumentException.class, () -> r.get((Enum<?>) null));
    }

    @Test
    void isConsistent() throws IOException {
        assertTrue(headed("h\n1,2,3\n").isConsistent());
        assertFalse(headed("h\n1,2\n").isConsistent());
        assertFalse(headed("h\n1,2,3,4\n").isConsistent());
        assertTrue(plain("1").isConsistent());
    }

    @Test
    void isMapped() throws IOException {
        final CSVRecord r = headed("h\n1,2,3\n");
        assertTrue(r.isMapped("A"));
        assertFalse(r.isMapped("Z"));
        assertFalse(r.isMapped(null));
        assertFalse(plain("1").isMapped("A"));
    }

    @Test
    void isSetByIndex() {
        final CSVRecord r = new CSVRecord(null, new String[] {"a", "b"}, null, 1, 0, 0);
        assertFalse(r.isSet(-1));
        assertTrue(r.isSet(0));
        assertTrue(r.isSet(1));
        assertFalse(r.isSet(2));
    }

    @Test
    void isSetByName() throws IOException {
        final CSVRecord r = headed("h\n1,2\n");
        assertTrue(r.isSet("A"));
        assertTrue(r.isSet("B"));
        assertFalse(r.isSet("C"));
        assertFalse(r.isSet("Z"));
        assertFalse(plain("1").isSet("A"));
    }

    @Test
    void iteratorStreamAndLists() throws IOException {
        final CSVRecord r = plain("a,b,c");
        final Iterator<String> it = r.iterator();
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());
        assertEquals(Arrays.asList("a", "b", "c"), r.toList());
        assertEquals(Arrays.asList("a", "b", "c"), r.stream().collect(Collectors.toList()));
        assertArrayEquals(new String[] {"a", "b", "c"}, r.values());
    }

    @Test
    void toMapUsesHeaderOrder() throws IOException {
        final Map<String, String> expected = new LinkedHashMap<>();
        expected.put("A", "1");
        expected.put("B", "2");
        expected.put("C", "3");
        final Map<String, String> actual = headed("h\n1,2,3\n").toMap();
        assertEquals(expected, actual);
        assertEquals(Arrays.asList("A", "B", "C"), Arrays.asList(actual.keySet().toArray()));
    }

    @Test
    void toMapSkipsMissingValues() throws IOException {
        final Map<String, String> m = headed("h\n1\n").toMap();
        assertEquals(1, m.size());
        assertEquals("1", m.get("A"));
    }

    @Test
    void toMapWithoutHeaderIsEmpty() throws IOException {
        assertTrue(plain("1,2").toMap().isEmpty());
    }

    @Test
    void putInAddsToGivenMap() throws IOException {
        final Map<String, String> target = new TreeMap<>();
        target.put("keep", "me");
        final Map<String, String> result = headed("h\n1,2,3\n").putIn(target);
        assertSame(target, result);
        assertEquals(4, result.size());
        assertEquals("me", result.get("keep"));
        assertEquals("2", result.get("B"));
    }

    @Test
    void putInWithoutHeaderReturnsSameMapUntouched() throws IOException {
        final Map<String, String> target = new TreeMap<>();
        assertSame(target, plain("1").putIn(target));
        assertTrue(target.isEmpty());
    }

    @Test
    void toStringFormat() throws IOException {
        final CSVRecord r = new CSVRecord(null, new String[] {"a", "b"}, "c", 3, 0, 0);
        assertEquals("CSVRecord [comment='c', recordNumber=3, values=[a, b]]", r.toString());
        assertEquals("CSVRecord [comment='null', recordNumber=1, values=[a]]", new CSVRecord(null, new String[] {"a"}, null, 1, 0, 0).toString());
    }

    @Test
    void parserIsExposed() throws IOException {
        final CSVParser p = CSVParser.parse("a", CSVFormat.DEFAULT);
        final CSVRecord r = p.iterator().next();
        assertSame(p, r.getParser());
    }
}
