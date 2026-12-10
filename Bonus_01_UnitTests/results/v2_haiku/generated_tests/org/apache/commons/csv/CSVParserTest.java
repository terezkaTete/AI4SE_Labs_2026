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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CSVParserTest {

    private static List<List<String>> rows(final String input, final CSVFormat format) throws IOException {
        final List<List<String>> result = new ArrayList<>();
        try (CSVParser parser = CSVParser.parse(input, format)) {
            for (final CSVRecord record : parser) {
                result.add(record.toList());
            }
        }
        return result;
    }

    private static List<List<String>> rows(final String input) throws IOException {
        return rows(input, CSVFormat.DEFAULT);
    }

    private static CSVFormat withBuilder(final CSVFormat.Builder builder) {
        return builder.get();
    }

    @Test
    void parsesRowsOfSimpleValues() throws IOException {
        assertEquals(Arrays.asList(Arrays.asList("a", "b", "c"), Arrays.asList("1", "2", "3")), rows("a,b,c\r\n1,2,3\r\n"));
    }

    @Test
    void lastRecordWithoutLineBreakIsReturned() throws IOException {
        assertEquals(Collections.singletonList(Arrays.asList("a", "b")), rows("a,b"));
    }

    @Test
    void emptyInputHasNoRecords() throws IOException {
        assertEquals(Collections.emptyList(), rows(""));
    }

    @Test
    void blankLinesAreSkippedByDefault() throws IOException {
        assertEquals(Arrays.asList(Collections.singletonList("a"), Collections.singletonList("b")), rows("a\n\nb\n"));
    }

    @Test
    void blankLineIsEmptyRecordWhenNotIgnored() throws IOException {
        final CSVFormat format = withBuilder(CSVFormat.DEFAULT.builder().setIgnoreEmptyLines(false));
        assertEquals(Arrays.asList(Collections.singletonList("a"), Collections.singletonList(""), Collections.singletonList("b")),
                rows("a\n\nb", format));
    }

    @Test
    void emptyFieldsAreEmptyStrings() throws IOException {
        assertEquals(Collections.singletonList(Arrays.asList("a", "", "c")), rows("a,,c"));
    }

    @Test
    void quotedFieldsKeepDelimitersAndDoubledQuotes() throws IOException {
        assertEquals(Collections.singletonList(Arrays.asList("a,b", "c\"d")), rows("\"a,b\",\"c\"\"d\"\r\n"));
    }

    @Test
    void quotedFieldMaySpanLines() throws IOException {
        assertEquals(Collections.singletonList(Arrays.asList("line1\nline2", "x")), rows("\"line1\nline2\",x"));
    }

    @Test
    void trailingDelimiterIsIgnoredWhenEnabled() throws IOException {
        final CSVFormat format = withBuilder(CSVFormat.DEFAULT.builder().setTrailingDelimiter(true));
        assertEquals(Collections.singletonList(Arrays.asList("a", "b")), rows("a,b,\n", format));
    }

    @Test
    void trailingDelimiterIsAnEmptyFieldByDefault() throws IOException {
        assertEquals(Collections.singletonList(Arrays.asList("a", "b", "")), rows("a,b,\n"));
    }

    @Test
    void quotedTrailingEmptyFieldIsKeptWhenTrailingDelimiterIgnored() throws IOException {
        final CSVFormat format = withBuilder(CSVFormat.DEFAULT.builder().setTrailingDelimiter(true));
        assertEquals(Collections.singletonList(Arrays.asList("a", "")), rows("a,\"\"\n", format));
    }

    @Test
    void whitespaceIsKeptUnlessTrimming() throws IOException {
        assertEquals(Collections.singletonList(Arrays.asList(" a ", " b ")), rows(" a , b "));
        final CSVFormat format = withBuilder(CSVFormat.DEFAULT.builder().setTrim(true));
        assertEquals(Collections.singletonList(Arrays.asList("a", "b")), rows(" a , b ", format));
    }

    @Test
    void surroundingSpacesAreIgnoredWhenConfigured() throws IOException {
        final CSVFormat format = withBuilder(CSVFormat.DEFAULT.builder().setIgnoreSurroundingSpaces(true));
        assertEquals(Collections.singletonList(Arrays.asList("a", "b")), rows("  a  ,  b  ", format));
    }

    @Test
    void escapeSequencesAreTranslatedInSimpleFields() throws IOException {
        final CSVFormat format = withBuilder(CSVFormat.DEFAULT.builder().setEscape('\\'));
        assertEquals(Collections.singletonList(Arrays.asList("a\nb", "x\\yz", "c,d")), rows("a\\nb,x\\yz,c\\,d", format));
    }

    @Test
    void commentLinesAreAttachedToFollowingRecord() throws IOException {
        final CSVFormat format = withBuilder(CSVFormat.DEFAULT.builder().setCommentMarker('#'));
        try (CSVParser parser = CSVParser.parse("#c1\n#c2\na,b\nx\n", format)) {
            final Iterator<CSVRecord> iterator = parser.iterator();
            final CSVRecord first = iterator.next();
            assertEquals("c1\nc2", first.getComment());
            assertEquals(Arrays.asList("a", "b"), first.toList());
            final CSVRecord second = iterator.next();
            assertFalse(second.hasComment());
            assertNull(second.getComment());
            assertEquals(Collections.singletonList("x"), second.toList());
        }
    }

    @Test
    void trailingCommentIsReportedAfterLastRecord() throws IOException {
        final CSVFormat format = withBuilder(CSVFormat.DEFAULT.builder().setCommentMarker('#'));
        try (CSVParser parser = CSVParser.parse("a\n#end\n", format)) {
            assertFalse(parser.hasTrailerComment());
            assertEquals(Collections.singletonList(Collections.singletonList("a")), parser.getRecords().stream()
                    .map(CSVRecord::toList).collect(java.util.stream.Collectors.toList()));
            assertTrue(parser.hasTrailerComment());
            assertEquals("end", parser.getTrailerComment());
        }
    }

    @Test
    void headerCommentIsCapturedWhenHeaderIsFirstRecord() throws IOException {
        final CSVFormat format = withBuilder(CSVFormat.DEFAULT.builder().setHeader().setCommentMarker('#'));
        try (CSVParser parser = CSVParser.parse("#hdr\nname,age\nAda,36\n", format)) {
            assertTrue(parser.hasHeaderComment());
            assertEquals("hdr", parser.getHeaderComment());
            assertEquals(Arrays.asList("name", "age"), parser.getHeaderNames());
        }
    }

    @Test
    void noHeaderCommentWhenNoneIsPresent() throws IOException {
        try (CSVParser parser = CSVParser.parse("a,b\n", CSVFormat.DEFAULT)) {
            assertFalse(parser.hasHeaderComment());
            assertNull(parser.getHeaderComment());
        }
    }

    @Test
    void firstEndOfLineIsDetected() throws IOException {
        try (CSVParser parser = CSVParser.parse("a\r\nb", CSVFormat.DEFAULT)) {
            parser.getRecords();
            assertEquals("\r\n", parser.getFirstEndOfLine());
        }
        try (CSVParser parser = CSVParser.parse("a\nb", CSVFormat.DEFAULT)) {
            parser.getRecords();
            assertEquals("\n", parser.getFirstEndOfLine());
        }
        try (CSVParser parser = CSVParser.parse("a", CSVFormat.DEFAULT)) {
            parser.getRecords();
            assertNull(parser.getFirstEndOfLine());
        }
    }

    @Test
    void recordNumbersAndPositionsAreTracked() throws IOException {
        try (CSVParser parser = CSVParser.parse("a\nbb\n", CSVFormat.DEFAULT)) {
            final List<CSVRecord> records = parser.getRecords();
            assertEquals(2, records.size());
            assertEquals(1, records.get(0).getRecordNumber());
            assertEquals(2, records.get(1).getRecordNumber());
            assertEquals(0, records.get(0).getCharacterPosition());
            assertEquals(2, records.get(1).getCharacterPosition());
            assertEquals(2, parser.getRecordNumber());
        }
    }

    @Test
    void currentLineNumberIsTrackedAfterReading() throws IOException {
        try (CSVParser parser = CSVParser.parse("a\nb\n", CSVFormat.DEFAULT)) {
            parser.getRecords();
            assertEquals(2, parser.getCurrentLineNumber());
        }
    }

    @Test
    void withFirstRecordAsHeaderMapsValuesByName() throws IOException {
        try (CSVParser parser = CSVParser.parse("name,age\nAda,36\n", CSVFormat.DEFAULT.withFirstRecordAsHeader())) {
            assertEquals(Arrays.asList("name", "age"), parser.getHeaderNames());
            final Map<String, Integer> expected = new LinkedHashMap<>();
            expected.put("name", 0);
            expected.put("age", 1);
            assertEquals(expected, parser.getHeaderMap());
            final CSVRecord record = parser.iterator().next();
            assertEquals("36", record.get("age"));
        }
    }

    @Test
    void headerMapIsACopy() throws IOException {
        try (CSVParser parser = CSVParser.parse("a,b\n1,2\n", CSVFormat.DEFAULT.withFirstRecordAsHeader())) {
            parser.getHeaderMap().clear();
            assertEquals(Arrays.asList("a", "b"), parser.getHeaderNames());
            assertEquals(2, parser.getHeaderMap().size());
        }
    }

    @Test
    void noHeaderMeansNoHeaderMap() throws IOException {
        try (CSVParser parser = CSVParser.parse("a,b\n", CSVFormat.DEFAULT)) {
            assertNull(parser.getHeaderMap());
            assertEquals(Collections.emptyList(), parser.getHeaderNames());
        }
    }

    @Test
    void explicitHeaderIsUsedAndFirstRecordIsData() throws IOException {
        final CSVFormat format = withBuilder(CSVFormat.DEFAULT.builder().setHeader("x", "y"));
        try (CSVParser parser = CSVParser.parse("1,2\n", format)) {
            assertEquals(Arrays.asList("x", "y"), parser.getHeaderNames());
            assertEquals(Collections.singletonList(Arrays.asList("1", "2")), parser.getRecords().stream()
                    .map(CSVRecord::toList).collect(java.util.stream.Collectors.toList()));
        }
    }

    @Test
    void explicitHeaderSkipsFirstRecordWhenConfigured() throws IOException {
        final CSVFormat format = withBuilder(CSVFormat.DEFAULT.builder().setHeader("x", "y").setSkipHeaderRecord(true));
        try (CSVParser parser = CSVParser.parse("h1,h2\n1,2\n", format)) {
            assertEquals(Collections.singletonList(Arrays.asList("1", "2")), parser.getRecords().stream()
                    .map(CSVRecord::toList).collect(java.util.stream.Collectors.toList()));
            assertEquals(Arrays.asList("x", "y"), parser.getHeaderNames());
        }
    }

    @Test
    void emptyInputWithFirstRecordHeaderHasEmptyHeaderMap() throws IOException {
        try (CSVParser parser = CSVParser.parse("", CSVFormat.DEFAULT.withFirstRecordAsHeader())) {
            assertEquals(Collections.emptyMap(), parser.getHeaderMap());
            assertEquals(Collections.emptyList(), parser.getHeaderNames());
            assertFalse(parser.iterator().hasNext());
        }
    }

    @Test
    void headerNamesAreMatchedIgnoringCaseWhenConfigured() throws IOException {
        final CSVFormat format = withBuilder(CSVFormat.DEFAULT.builder().setHeader().setIgnoreHeaderCase(true));
        try (CSVParser parser = CSVParser.parse("Name\nAda\n", format)) {
            final CSVRecord record = parser.iterator().next();
            assertEquals("Ada", record.get("name"));
            assertTrue(parser.getHeaderMap().containsKey("NAME"));
        }
    }

    @Test
    void duplicateHeaderNamesAreRejectedWhenDisallowed() {
        final CSVFormat format = withBuilder(CSVFormat.DEFAULT.builder().setHeader().setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW));
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> CSVParser.parse("a,a\n1,2\n", format));
        assertEquals("The header contains a duplicate name: \"a\" in [a, a]. If this is valid then use CSVFormat.Builder.setDuplicateHeaderMode().",
                e.getMessage());
    }

    @Test
    void duplicateHeaderNamesAreAllowedByDefault() throws IOException {
        try (CSVParser parser = CSVParser.parse("a,a\n1,2\n", CSVFormat.DEFAULT.withFirstRecordAsHeader())) {
            assertEquals(Arrays.asList("a", "a"), parser.getHeaderNames());
            final Map<String, Integer> expected = new LinkedHashMap<>();
            expected.put("a", 1);
            assertEquals(expected, parser.getHeaderMap());
        }
    }

    @Test
    void repeatedBlankHeaderNamesAreAllowedWhenEmptyDuplicatesAreAllowed() throws IOException {
        final CSVFormat format = withBuilder(CSVFormat.DEFAULT.builder().setHeader().setAllowMissingColumnNames(true)
                .setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_EMPTY));
        try (CSVParser parser = CSVParser.parse("a,,,b\n1,2,3,4\n", format)) {
            assertEquals(Arrays.asList("a", "", "", "b"), parser.getHeaderNames());
        }
    }

    @Test
    void blankHeaderNameIsRejectedByDefault() {
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> CSVParser.parse("a,,b\n", CSVFormat.DEFAULT.withFirstRecordAsHeader()));
        assertEquals("A header name is missing in [a, , b]", e.getMessage());
    }

    @Test
    void nullStringIsReadAsNullWhenUnquoted() throws IOException {
        final CSVFormat format = withBuilder(CSVFormat.DEFAULT.builder().setNullString("NULL"));
        assertEquals(Collections.singletonList(Arrays.asList(null, "x")), rows("NULL,x", format));
    }

    @Test
    void quotedNullStringIsReadAsNullByDefault() throws IOException {
        final CSVFormat format = withBuilder(CSVFormat.DEFAULT.builder().setNullString("NULL"));
        assertEquals(Collections.singletonList(Arrays.asList(null, "x")), rows("\"NULL\",x", format));
    }

    @Test
    void quotedNullStringIsKeptInNonNullQuoteMode() throws IOException {
        final CSVFormat format = withBuilder(CSVFormat.DEFAULT.builder().setNullString("NULL").setQuoteMode(QuoteMode.ALL_NON_NULL));
        assertEquals(Arrays.asList(Arrays.asList("NULL", "x"), Arrays.asList(null, "y")), rows("\"NULL\",x\nNULL,y", format));
    }

    @Test
    void unquotedEmptyFieldIsNullInNonNullQuoteMode() throws IOException {
        final CSVFormat format = withBuilder(CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.NON_NUMERIC));
        assertEquals(Collections.singletonList(Arrays.asList("a", null, "")), rows("a,,\"\"", format));
    }

    @Test
    void emptyFieldStaysEmptyStringWithoutStrictQuoting() throws IOException {
        assertEquals(Collections.singletonList(Arrays.asList("a", "", "")), rows("a,,\"\""));
    }

    @Test
    void maxRowsLimitsRecords() throws IOException {
        final CSVFormat format = withBuilder(CSVFormat.DEFAULT.builder().setMaxRows(1));
        assertEquals(Collections.singletonList(Collections.singletonList("a")), rows("a\nb\nc", format));
    }

    @Test
    void escapedCharacterInsideQuotesIsUnescaped() throws IOException {
        final CSVFormat format = withBuilder(CSVFormat.DEFAULT.builder().setEscape('\\'));
        assertEquals(Collections.singletonList(Collections.singletonList("a\"b")), rows("\"a\\\"b\"", format));
    }

    @Test
    void unterminatedQuoteIsRejectedWhenIteratingRecords() {
        final UncheckedIOException e = assertThrows(UncheckedIOException.class, () -> rows("\"abc"));
        assertTrue(e.getCause() instanceof CSVException);
        assertEquals("(startline 1) EOF reached before encapsulated token finished", e.getCause().getMessage());
    }

    @Test
    void invalidCharacterAfterQuoteIsRejectedWhenIteratingRecords() {
        final UncheckedIOException e = assertThrows(UncheckedIOException.class, () -> rows("\"a\"x,b"));
        assertTrue(e.getCause() instanceof CSVException);
    }

    @Test
    void iteratorThrowsWhenNoMoreRecords() throws IOException {
        try (CSVParser parser = CSVParser.parse("a\n", CSVFormat.DEFAULT)) {
            final Iterator<CSVRecord> iterator = parser.iterator();
            assertEquals(Collections.singletonList("a"), iterator.next().toList());
            assertFalse(iterator.hasNext());
            final NoSuchElementException e = assertThrows(NoSuchElementException.class, iterator::next);
            assertEquals("No more CSV records available", e.getMessage());
        }
    }

    @Test
    void hasNextIsIdempotentAndDoesNotSkipRecords() throws IOException {
        try (CSVParser parser = CSVParser.parse("a\nb\n", CSVFormat.DEFAULT)) {
            final Iterator<CSVRecord> iterator = parser.iterator();
            assertTrue(iterator.hasNext());
            assertTrue(iterator.hasNext());
            assertEquals(Collections.singletonList("a"), iterator.next().toList());
            assertEquals(Collections.singletonList("b"), iterator.next().toList());
            assertFalse(iterator.hasNext());
        }
    }

    @Test
    void removeIsNotSupported() throws IOException {
        try (CSVParser parser = CSVParser.parse("a\n", CSVFormat.DEFAULT)) {
            assertThrows(UnsupportedOperationException.class, () -> parser.iterator().remove());
        }
    }

    @Test
    void closedParserHasNoRecordsAndRejectsNext() throws IOException {
        final CSVParser parser = CSVParser.parse("a\nb\n", CSVFormat.DEFAULT);
        final Iterator<CSVRecord> iterator = parser.iterator();
        assertTrue(iterator.hasNext());
        parser.close();
        assertTrue(parser.isClosed());
        assertFalse(iterator.hasNext());
        final NoSuchElementException e = assertThrows(NoSuchElementException.class, iterator::next);
        assertEquals("CSVParser has been closed", e.getMessage());
    }

    @Test
    void streamVisitsEveryRecord() throws IOException {
        try (CSVParser parser = CSVParser.parse("a\nb\nc\n", CSVFormat.DEFAULT)) {
            assertEquals(3, parser.stream().count());
        }
    }

    @Test
    void streamOfEmptyInputIsEmpty() throws IOException {
        try (CSVParser parser = CSVParser.parse("", CSVFormat.DEFAULT)) {
            assertEquals(0, parser.stream().count());
        }
    }

    @Test
    void parsesFromReader() throws IOException {
        try (CSVParser parser = CSVParser.parse(new StringReader("a,b\n"), CSVFormat.DEFAULT)) {
            assertEquals(Collections.singletonList(Arrays.asList("a", "b")), parser.getRecords().stream()
                    .map(CSVRecord::toList).collect(java.util.stream.Collectors.toList()));
        }
    }

    @Test
    void nullFormatFallsBackToDefault() throws IOException {
        try (CSVParser parser = CSVParser.parse("a,b\n", (CSVFormat) null)) {
            assertEquals(Arrays.asList("a", "b"), parser.iterator().next().toList());
        }
    }

    @Test
    void parsesFromInputStreamUsingCharset() throws IOException {
        final byte[] bytes = "é,a\n".getBytes(StandardCharsets.UTF_8);
        try (CSVParser parser = CSVParser.parse(new ByteArrayInputStream(bytes), StandardCharsets.UTF_8, CSVFormat.DEFAULT)) {
            assertEquals(Collections.singletonList(Arrays.asList("é", "a")), parser.getRecords().stream()
                    .map(CSVRecord::toList).collect(java.util.stream.Collectors.toList()));
        }
    }

    @Test
    void parsesFromFileAndPath(@TempDir final Path dir) throws IOException {
        final Path file = dir.resolve("data.csv");
        Files.write(file, "a,b\n".getBytes(StandardCharsets.UTF_8));
        try (CSVParser parser = CSVParser.parse(file.toFile(), StandardCharsets.UTF_8, CSVFormat.DEFAULT)) {
            assertEquals(Collections.singletonList(Arrays.asList("a", "b")), parser.getRecords().stream()
                    .map(CSVRecord::toList).collect(java.util.stream.Collectors.toList()));
        }
        try (CSVParser parser = CSVParser.parse(file, StandardCharsets.UTF_8, CSVFormat.DEFAULT)) {
            assertEquals(1, parser.getRecords().size());
        }
    }

    @Test
    void parsesFromUrl(@TempDir final Path dir) throws IOException {
        final Path file = dir.resolve("data.csv");
        Files.write(file, "x,y\n".getBytes(StandardCharsets.UTF_8));
        final URL url = file.toUri().toURL();
        try (CSVParser parser = CSVParser.parse(url, StandardCharsets.UTF_8, CSVFormat.DEFAULT)) {
            assertEquals(Collections.singletonList(Arrays.asList("x", "y")), parser.getRecords().stream()
                    .map(CSVRecord::toList).collect(java.util.stream.Collectors.toList()));
        }
    }

    @Test
    void nullSourcesAreRejected() {
        assertEquals("file", assertThrows(NullPointerException.class,
                () -> CSVParser.parse((File) null, StandardCharsets.UTF_8, CSVFormat.DEFAULT)).getMessage());
        assertEquals("path", assertThrows(NullPointerException.class,
                () -> CSVParser.parse((Path) null, StandardCharsets.UTF_8, CSVFormat.DEFAULT)).getMessage());
        assertEquals("url", assertThrows(NullPointerException.class,
                () -> CSVParser.parse((URL) null, StandardCharsets.UTF_8, CSVFormat.DEFAULT)).getMessage());
        assertEquals("string", assertThrows(NullPointerException.class,
                () -> CSVParser.parse((String) null, CSVFormat.DEFAULT)).getMessage());
    }

    @Test
    void builderCreatesParserWithDefaults() throws IOException {
        try (CSVParser parser = CSVParser.builder().setReader(new StringReader("a,b\n")).get()) {
            assertEquals(Collections.singletonList(Arrays.asList("a", "b")), parser.getRecords().stream()
                    .map(CSVRecord::toList).collect(java.util.stream.Collectors.toList()));
        }
    }

    @Test
    void builderOffsetsAffectRecordNumberAndPosition() throws IOException {
        try (CSVParser parser = CSVParser.builder().setReader(new StringReader("a\n")).setFormat(CSVFormat.DEFAULT)
                .setRecordNumber(5).setCharacterOffset(100).get()) {
            final CSVRecord record = parser.iterator().next();
            assertEquals(5, record.getRecordNumber());
            assertEquals(100, record.getCharacterPosition());
        }
    }

    @Test
    void deprecatedConstructorsStillParse() throws IOException {
        try (CSVParser parser = new CSVParser(new StringReader("a\nb\n"), CSVFormat.DEFAULT)) {
            assertEquals(2, parser.getRecords().size());
        }
        try (CSVParser parser = new CSVParser(new StringReader("a\n"), CSVFormat.DEFAULT, 0, 5)) {
            assertEquals(5, parser.iterator().next().getRecordNumber());
        }
    }

    @Test
    void builderAcceptsPathFileAndUriOrigins(@TempDir final Path dir) throws IOException {
        final Path file = dir.resolve("data.csv");
        Files.write(file, "a,b\n".getBytes(StandardCharsets.UTF_8));
        try (CSVParser parser = CSVParser.builder().setPath(file).setCharset(StandardCharsets.UTF_8).setFormat(CSVFormat.DEFAULT).get()) {
            assertEquals(Arrays.asList("a", "b"), parser.iterator().next().toList());
        }
        try (CSVParser parser = CSVParser.builder().setFile(file.toFile()).setCharset(StandardCharsets.UTF_8).get()) {
            assertEquals(Arrays.asList("a", "b"), parser.iterator().next().toList());
        }
        try (CSVParser parser = CSVParser.builder().setURI(file.toUri()).setCharset(StandardCharsets.UTF_8).get()) {
            assertEquals(Arrays.asList("a", "b"), parser.iterator().next().toList());
        }
    }

    @Test
    void byteOffsetIsUsedForRecordBytePosition() throws IOException {
        try (CSVParser parser = CSVParser.builder().setReader(new StringReader("a\n")).setFormat(CSVFormat.DEFAULT).setByteOffset(7).get()) {
            assertEquals(7, parser.iterator().next().getBytePosition());
        }
    }

    @Test
    void headerNullEntryIsNotMappedWhenMissingColumnsAreAllowed() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setHeader("a", null).setAllowMissingColumnNames(true).get();
        try (CSVParser parser = CSVParser.parse("1,2\n", format)) {
            assertEquals(Collections.singletonList("a"), parser.getHeaderNames());
            assertEquals(2, parser.getHeaderCount());
        }
    }

    @Test
    void duplicateNamesAreRejectedWhenOnlyEmptyDuplicatesAreAllowed() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setHeader().setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_EMPTY).get();
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> CSVParser.parse("a,a\n", format));
        assertEquals("The header contains a duplicate name: \"a\" in [a, a]. If this is valid then use CSVFormat.Builder.setDuplicateHeaderMode().",
                e.getMessage());
    }

    @Test
    void explicitHeaderIsKeptWhenSkippingWithoutRecords() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setHeader("x").setSkipHeaderRecord(true).get();
        try (CSVParser parser = CSVParser.parse("", format)) {
            assertEquals(Collections.singletonList("x"), parser.getHeaderNames());
            assertFalse(parser.iterator().hasNext());
        }
    }

    @Test
    void blankHeaderNameCannotRepeatAfterAnotherMissingName() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setHeader().setAllowMissingColumnNames(true)
                .setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get();
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> CSVParser.parse(",a,\n", format));
        assertEquals("The header contains a duplicate name: \"\" in [, a, ]. If this is valid then use CSVFormat.Builder.setDuplicateHeaderMode().",
                e.getMessage());
    }

    @Test
    void recordBytePositionCountsEncodedBytes() throws IOException {
        final byte[] bytes = "é\nb\n".getBytes(StandardCharsets.UTF_8);
        try (CSVParser parser = CSVParser.builder().setInputStream(new ByteArrayInputStream(bytes)).setCharset(StandardCharsets.UTF_8)
                .setTrackBytes(true).setFormat(CSVFormat.DEFAULT).get()) {
            final Iterator<CSVRecord> iterator = parser.iterator();
            assertEquals(0, iterator.next().getBytePosition());
            // "é" is two bytes and the line feed is one.
            assertEquals(3, iterator.next().getBytePosition());
        }
    }

    @Test
    void escapedNullStringIsKeptAsValue() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setEscape('\\').setNullString("\n").get();
        assertEquals(Collections.singletonList(Collections.singletonList("\n")), rows("\\n", format));
    }

    @Test
    void unquotedEmptyFieldsStayEmptyForNonStrictQuoteModes() throws IOException {
        assertEquals(Collections.singletonList(Arrays.asList("a", "", "")), rows("a,,", CSVFormat.DEFAULT.withQuoteMode(QuoteMode.ALL)));
        assertEquals(Collections.singletonList(Arrays.asList("a", "", "")), rows("a,,", CSVFormat.DEFAULT.withQuoteMode(QuoteMode.MINIMAL)));
    }
}
