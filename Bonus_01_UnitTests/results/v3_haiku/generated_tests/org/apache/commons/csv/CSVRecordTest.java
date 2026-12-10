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

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.StringReader;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

class CSVRecordTest {

    enum Col { NAME, AGE }

    private static CSVRecord detached(final String comment, final String... values) {
        return new CSVRecord(null, values, comment, 7, 11, 13);
    }

    private static CSVRecord withHeader(final String input, final String... header) throws IOException {
        final CSVParser parser = CSVParser.parse(input, CSVFormat.DEFAULT.withHeader(header).withSkipHeaderRecord(false));
        return parser.iterator().next();
    }

    @Test
    void indexedAccessReturnsValue() {
        final CSVRecord record = detached(null, "a", "b");
        assertEquals("a", record.get(0));
        assertEquals("b", record.get(1));
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> record.get(2));
    }

    @Test
    void nullValuesBecomeEmptyArray() {
        final CSVRecord record = new CSVRecord(null, null, null, 1, 0, 0);
        assertEquals(0, record.size());
        assertArrayEquals(new String[0], record.values());
    }

    @Test
    void metadataAccessorsReturnConstructorValues() {
        final CSVRecord record = detached("note", "a");
        assertEquals("note", record.getComment());
        assertTrue(record.hasComment());
        assertEquals(7, record.getRecordNumber());
        assertEquals(11, record.getCharacterPosition());
        assertEquals(13, record.getBytePosition());
        assertNull(record.getParser());
    }

    @Test
    void recordWithoutCommentReportsNoComment() {
        final CSVRecord record = detached(null, "a");
        assertFalse(record.hasComment());
        assertNull(record.getComment());
    }

    @Test
    void sizeAndIsSetReflectValueCount() {
        final CSVRecord record = detached(null, "a", "b");
        assertEquals(2, record.size());
        assertTrue(record.isSet(0));
        assertTrue(record.isSet(1));
        assertFalse(record.isSet(2));
        assertFalse(record.isSet(-1));
    }

    @Test
    void isSetByNameIsFalseWithoutMapping() {
        final CSVRecord record = detached(null, "a");
        assertFalse(record.isSet("a"));
        assertFalse(record.isMapped("a"));
        assertFalse(record.isMapped(null));
        assertFalse(record.isSet((String) null));
    }

    @Test
    void getByNameWithoutMappingThrowsIllegalState() {
        final CSVRecord record = detached(null, "a");
        assertThrows(IllegalStateException.class, () -> record.get("a"));
        assertThrows(IllegalStateException.class, () -> record.get(Col.NAME));
    }

    @Test
    void isConsistentWithoutMappingIsTrue() {
        assertTrue(detached(null, "a", "b").isConsistent());
    }

    @Test
    void getByNameUsesHeaderMapping() throws IOException {
        final CSVRecord record = withHeader("Ann,30\n", "NAME", "AGE");
        assertEquals("Ann", record.get("NAME"));
        assertEquals("Ann", record.get(Col.NAME));
        assertEquals("30", record.get(Col.AGE));
        assertTrue(record.isMapped("AGE"));
        assertTrue(record.isSet("AGE"));
        assertTrue(record.isConsistent());
    }

    @Test
    void getByMissingNameThrowsWithHelpfulMessage() throws IOException {
        final CSVRecord record = withHeader("Ann,30\n", "NAME", "AGE");
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> record.get("ZIP"));
        assertEquals("Mapping for ZIP not found, expected one of [NAME, AGE]", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> record.get((String) null));
        assertThrows(IllegalArgumentException.class, () -> record.get((Enum<?>) null));
    }

    @Test
    void getByNameBeyondShortRecordThrows() throws IOException {
        final CSVRecord record = withHeader("Ann\n", "NAME", "AGE");
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> record.get("AGE"));
        assertEquals("Index for header 'AGE' is 1 but CSVRecord only has 1 values!", e.getMessage());
        assertFalse(record.isSet("AGE"));
        assertTrue(record.isSet("NAME"));
        assertFalse(record.isConsistent());
    }

    @Test
    void toListToMapAndIterationExposeAllValues() throws IOException {
        final CSVRecord record = withHeader("Ann,30\n", "NAME", "AGE");
        assertEquals(Arrays.asList("Ann", "30"), record.toList());
        final Map<String, String> expected = new LinkedHashMap<>();
        expected.put("NAME", "Ann");
        expected.put("AGE", "30");
        assertEquals(expected, record.toMap());
        assertEquals(expected, record.putIn(new LinkedHashMap<>()));
        final StringBuilder joined = new StringBuilder();
        for (final String value : record) {
            joined.append(value).append('|');
        }
        assertEquals("Ann|30|", joined.toString());
        assertEquals("Ann,30", record.stream().reduce((x, y) -> x + "," + y).orElse(""));
    }

    @Test
    void putInSkipsHeaderColumnsMissingFromRecord() throws IOException {
        final CSVRecord record = withHeader("Ann\n", "NAME", "AGE");
        final Map<String, String> expected = new LinkedHashMap<>();
        expected.put("NAME", "Ann");
        assertEquals(expected, record.toMap());
    }

    @Test
    void putInWithoutMappingReturnsMapUnchanged() {
        final Map<String, String> map = new LinkedHashMap<>();
        map.put("k", "v");
        final Map<String, String> result = detached(null, "a").putIn(map);
        assertSame(map, result);
        assertEquals(Collections.singletonMap("k", "v"), result);
    }

    @Test
    void toMapWithoutMappingIsEmpty() {
        assertTrue(detached(null, "a").toMap().isEmpty());
    }

    @Test
    void toStringShowsCommentRecordNumberAndValues() {
        assertEquals("CSVRecord [comment='null', recordNumber=7, values=[a, b]]", detached(null, "a", "b").toString());
        assertEquals("CSVRecord [comment='c', recordNumber=7, values=[]]", detached("c").toString());
    }

    @Test
    void serializationRoundTripKeepsValuesAndMetadata() throws IOException, ClassNotFoundException {
        final CSVRecord original = detached("note", "a", "b");
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(original);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            final CSVRecord copy = (CSVRecord) in.readObject();
            assertArrayEquals(original.values(), copy.values());
            assertEquals(original.getComment(), copy.getComment());
            assertEquals(original.getRecordNumber(), copy.getRecordNumber());
            assertNull(copy.getParser());
        }
    }

    @Test
    void iteratorOverDetachedRecordIsIndependent() {
        final CSVRecord record = detached(null, "x");
        assertEquals("x", record.iterator().next());
        assertEquals(1, record.toList().size());
    }

    @Test
    void recordFromParserReturnsThatParser() throws IOException {
        try (CSVParser parser = CSVParser.parse("a,b", CSVFormat.DEFAULT)) {
            final CSVRecord record = parser.iterator().next();
            assertSame(parser, record.getParser());
        }
    }
}
