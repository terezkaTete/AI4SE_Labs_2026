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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

class CSVRecordTest {

    enum Column {
        name, age
    }

    /** Parses a document whose first line is a header; the caller closes the parser. */
    private static CSVParser headerParser(final String document) throws IOException {
        return CSVParser.parse(document, CSVFormat.DEFAULT.withFirstRecordAsHeader());
    }

    private static CSVRecord recordOf(final String... values) {
        return new CSVRecord(null, values, null, 7, 0, 0);
    }

    @Test
    void valuesAreReturnedByIndex() {
        final CSVRecord record = recordOf("a", "b");
        assertEquals(2, record.size());
        assertEquals("a", record.get(0));
        assertEquals("b", record.get(1));
        assertEquals(Arrays.asList("a", "b"), record.toList());
    }

    @Test
    void indexOutOfRangeIsRejected() {
        final CSVRecord record = recordOf("a");
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> record.get(1));
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> record.get(-1));
    }

    @Test
    void nullValuesBecomeEmptyRecord() {
        final CSVRecord record = new CSVRecord(null, null, null, 1, 0, 0);
        assertEquals(0, record.size());
        assertEquals(0, record.values().length);
        assertFalse(record.stream().findAny().isPresent());
    }

    @Test
    void recordNumberAndPositionsAreKept() {
        final CSVRecord record = new CSVRecord(null, new String[] { "a" }, null, 7, 11, 13);
        assertEquals(7, record.getRecordNumber());
        assertEquals(11, record.getCharacterPosition());
        assertEquals(13, record.getBytePosition());
    }

    @Test
    void commentIsKeptAndReported() {
        final CSVRecord withComment = new CSVRecord(null, new String[] { "a" }, "hello", 1, 0, 0);
        assertTrue(withComment.hasComment());
        assertEquals("hello", withComment.getComment());

        final CSVRecord withoutComment = recordOf("a");
        assertFalse(withoutComment.hasComment());
        assertNull(withoutComment.getComment());
    }

    @Test
    void getByNameWithoutHeaderMappingIsRejected() {
        final CSVRecord record = recordOf("a");
        final IllegalStateException e = assertThrows(IllegalStateException.class, () -> record.get("x"));
        assertEquals("No header mapping was specified, the record values can't be accessed by name", e.getMessage());
        assertThrows(IllegalStateException.class, () -> record.get(Column.name));
    }

    @Test
    void isSetByIndexChecksBounds() {
        final CSVRecord record = recordOf("a", "b");
        assertTrue(record.isSet(0));
        assertTrue(record.isSet(1));
        assertFalse(record.isSet(2));
        assertFalse(record.isSet(-1));
    }

    @Test
    void mappingQueriesAreFalseWithoutParser() {
        final CSVRecord record = recordOf("a");
        assertFalse(record.isMapped("name"));
        assertFalse(record.isSet("name"));
        assertTrue(record.isConsistent());
        assertNull(record.getParser());
    }

    @Test
    void putInWithoutHeaderMappingLeavesMapUntouched() {
        final Map<String, String> map = new LinkedHashMap<>();
        assertSame(map, recordOf("a").putIn(map));
        assertTrue(map.isEmpty());
        assertTrue(recordOf("a").toMap().isEmpty());
    }

    @Test
    void iteratorAndStreamVisitValuesInOrder() {
        final CSVRecord record = recordOf("x", "y", "z");
        final Iterator<String> iterator = record.iterator();
        assertEquals("x", iterator.next());
        assertEquals("y", iterator.next());
        assertEquals("z", iterator.next());
        assertFalse(iterator.hasNext());
        assertEquals("x,y,z", record.stream().collect(Collectors.joining(",")));
    }

    @Test
    void toStringShowsCommentRecordNumberAndValues() {
        assertEquals("CSVRecord [comment='null', recordNumber=7, values=[a, b]]", recordOf("a", "b").toString());
        assertEquals("CSVRecord [comment='c', recordNumber=1, values=[]]", new CSVRecord(null, null, "c", 1, 0, 0).toString());
    }

    @Test
    void mappedAccessByName() throws IOException {
        try (CSVParser parser = headerParser("name,age\nAda,36\n")) {
            final CSVRecord record = parser.iterator().next();
            assertEquals("Ada", record.get("name"));
            assertEquals("36", record.get("age"));
            assertEquals("Ada", record.get(Column.name));
            assertEquals("36", record.get(Column.age));
            assertTrue(record.isMapped("age"));
            assertTrue(record.isSet("age"));
            assertFalse(record.isMapped("missing"));
            assertFalse(record.isMapped(null));
            assertTrue(record.isConsistent());
            assertSame(parser, record.getParser());
        }
    }

    @Test
    void unknownNameIsRejectedWithAvailableNames() throws IOException {
        try (CSVParser parser = headerParser("name,age\nAda,36\n")) {
            final CSVRecord record = parser.iterator().next();
            final IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> record.get("missing"));
            assertEquals("Mapping for missing not found, expected one of [name, age]", e.getMessage());
            final IllegalArgumentException nullName = assertThrows(IllegalArgumentException.class, () -> record.get((String) null));
            assertEquals("Mapping for null not found, expected one of [name, age]", nullName.getMessage());
        }
    }

    @Test
    void shortRecordIsInconsistentAndRejectsMissingColumns() throws IOException {
        try (CSVParser parser = headerParser("name,age\nBob\n")) {
            final CSVRecord record = parser.iterator().next();
            assertFalse(record.isConsistent());
            assertFalse(record.isSet("age"));
            assertTrue(record.isSet("name"));
            assertEquals("Bob", record.get("name"));
            final IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> record.get("age"));
            assertEquals("Index for header 'age' is 1 but CSVRecord only has 1 values!", e.getMessage());
        }
    }

    @Test
    void putInCopiesOnlyPresentColumns() throws IOException {
        try (CSVParser parser = headerParser("name,age\nBob\n")) {
            final CSVRecord record = parser.iterator().next();
            final Map<String, String> map = record.putIn(new TreeMap<>());
            assertEquals("{name=Bob}", map.toString());
        }
    }

    @Test
    void toMapKeepsHeaderOrder() throws IOException {
        try (CSVParser parser = headerParser("name,age\nAda,36\n")) {
            final CSVRecord record = parser.iterator().next();
            final Map<String, String> map = record.toMap();
            assertEquals("{name=Ada, age=36}", map.toString());
            assertEquals(Arrays.asList("name", "age"), new ArrayList<>(map.keySet()));
        }
    }

    @Test
    void recordNumbersStartAtOneAfterHeaderRecord() throws IOException {
        // The header line is consumed while the parser is constructed, and the counter is reset afterwards.
        try (CSVParser parser = headerParser("name,age\nAda,36\nBob,41\n")) {
            final Iterator<CSVRecord> iterator = parser.iterator();
            assertEquals(1, iterator.next().getRecordNumber());
            assertEquals(2, iterator.next().getRecordNumber());
        }
    }

    @Test
    void nullEnumLookupIsRejectedAsUnmappedName() throws IOException {
        try (CSVParser parser = headerParser("name,age\nAda,36\n")) {
            final CSVRecord record = parser.iterator().next();
            final IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> record.get((Enum<?>) null));
            assertEquals("Mapping for null not found, expected one of [name, age]", e.getMessage());
        }
    }
}
