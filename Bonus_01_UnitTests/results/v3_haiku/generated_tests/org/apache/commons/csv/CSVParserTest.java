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
import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CSVParserTest {

    enum Header { A, B }

    @TempDir
    Path tempDir;

    private static List<List<String>> records(final String input, final CSVFormat format) throws IOException {
        try (CSVParser parser = CSVParser.parse(input, format)) {
            final List<List<String>> result = new ArrayList<>();
            for (final CSVRecord record : parser) {
                result.add(record.toList());
            }
            return result;
        }
    }

    private static List<List<String>> records(final String input) throws IOException {
        return records(input, CSVFormat.DEFAULT);
    }

    /**
     * Runs the executable, which reads records through the iterator, and returns the CSVException it wraps.
     */
    private static CSVException assertCsvError(final org.junit.jupiter.api.function.Executable executable) {
        final UncheckedIOException e = assertThrows(UncheckedIOException.class, executable);
        final Throwable cause = e.getCause();
        assertTrue(cause instanceof CSVException, "cause was " + cause);
        return (CSVException) cause;
    }

    private static CSVRecord firstRecord(final String input, final CSVFormat format) throws IOException {
        try (CSVParser parser = CSVParser.parse(input, format)) {
            return parser.iterator().next();
        }
    }

    @Test
    void parsesSimpleRecords() throws IOException {
        assertEquals(Arrays.asList(Arrays.asList("a", "b", "c"), Arrays.asList("1", "2", "3")), records("a,b,c\n1,2,3\n"));
    }

    @Test
    void emptyInputYieldsNoRecords() throws IOException {
        assertEquals(Collections.emptyList(), records(""));
        try (CSVParser parser = CSVParser.parse("", CSVFormat.DEFAULT)) {
            assertFalse(parser.iterator().hasNext());
            assertTrue(parser.getRecords().isEmpty());
        }
    }

    @Test
    void lastRecordWithoutLineEndingIsReturned() throws IOException {
        assertEquals(Arrays.asList(Arrays.asList("a", "b")), records("a,b"));
    }

    @Test
    void blankLinesAreSkippedByDefault() throws IOException {
        assertEquals(Arrays.asList(Arrays.asList("a"), Arrays.asList("b")), records("a\n\nb\n"));
    }

    @Test
    void blankLinesProduceEmptyRecordsWhenNotIgnored() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setIgnoreEmptyLines(false).get();
        assertEquals(Arrays.asList(Arrays.asList("a"), Arrays.asList(""), Arrays.asList("b")), records("a\n\nb\n", format));
    }

    @Test
    void firstEndOfLineIsDetectedForEachStyle() throws IOException {
        try (CSVParser parser = CSVParser.parse("a\r\nb\r\n", CSVFormat.DEFAULT)) {
            parser.getRecords();
            assertEquals("\r\n", parser.getFirstEndOfLine());
        }
        try (CSVParser parser = CSVParser.parse("a\nb", CSVFormat.DEFAULT)) {
            parser.getRecords();
            assertEquals("\n", parser.getFirstEndOfLine());
        }
        try (CSVParser parser = CSVParser.parse("a\rb", CSVFormat.DEFAULT)) {
            parser.getRecords();
            assertEquals("\r", parser.getFirstEndOfLine());
        }
        try (CSVParser parser = CSVParser.parse("a,b", CSVFormat.DEFAULT)) {
            parser.getRecords();
            assertNull(parser.getFirstEndOfLine());
        }
    }

    @Test
    void quotedFieldKeepsDelimiterAndLineBreak() throws IOException {
        assertEquals(Arrays.asList(Arrays.asList("a,b", "c\nd")), records("\"a,b\",\"c\nd\"\n"));
    }

    @Test
    void doubledQuoteBecomesSingleQuote() throws IOException {
        assertEquals(Arrays.asList(Arrays.asList("a\"b")), records("\"a\"\"b\"\n"));
    }

    @Test
    void quotedFieldAtEndOfInputWithoutLineEnding() throws IOException {
        assertEquals(Arrays.asList(Arrays.asList("a")), records("\"a\""));
    }

    @Test
    void whitespaceAfterClosingQuoteIsIgnored() throws IOException {
        assertEquals(Arrays.asList(Arrays.asList("a", "b")), records("\"a\"  ,b\n"));
    }

    @Test
    void invalidCharacterAfterClosingQuoteThrows() {
        final CSVException e = assertCsvError(() -> records("\"a\"x,b\n"));
        assertTrue(e.getMessage().startsWith("Invalid character between encapsulated token and delimiter at line: 1"));
    }

    @Test
    void trailingDataAfterClosingQuoteIsKeptWhenEnabled() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setTrailingData(true).get();
        assertEquals(Arrays.asList(Arrays.asList("ax", "b")), records("\"a\"x,b\n", format));
    }

    @Test
    void trailingDataAtEndOfLineIsKeptWhenEnabled() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setTrailingData(true).get();
        assertEquals(Arrays.asList(Arrays.asList("ax")), records("\"a\"x\n", format));
    }

    @Test
    void unterminatedQuoteThrows() {
        final CSVException e = assertCsvError(() -> records("\"abc"));
        assertEquals("(startline 1) EOF reached before encapsulated token finished", e.getMessage());
    }

    @Test
    void lenientEofAcceptsUnterminatedQuote() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setLenientEof(true).get();
        assertEquals(Arrays.asList(Arrays.asList("abc")), records("\"abc", format));
    }

    @Test
    void escapedDelimiterNewlineAndBackslashAreUnescaped() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.withEscape('\\');
        assertEquals(Arrays.asList(Arrays.asList("a,b", "c\nd\\e")), records("a\\,b,c\\nd\\\\e\n", format));
    }

    @Test
    void escapeFollowedByUnknownCharacterIsKeptVerbatim() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.withEscape('\\');
        assertEquals(Arrays.asList(Arrays.asList("a\\xb")), records("a\\xb\n", format));
    }

    @Test
    void controlEscapesCoverAllLetters() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.withEscape('\\');
        assertEquals(Arrays.asList(Arrays.asList("\r\t\b\f")), records("\\r\\t\\b\\f\n", format));
    }

    @Test
    void escapeAtEndOfInputThrows() {
        final CSVFormat format = CSVFormat.DEFAULT.withEscape('\\');
        final CSVException e = assertCsvError(() -> records("a\\", format));
        assertEquals("EOF while processing escape sequence", e.getMessage());
    }

    @Test
    void escapedQuoteInsideQuotedField() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.withEscape('\\');
        assertEquals(Arrays.asList(Arrays.asList("x\"y")), records("\"x\\\"y\"\n", format));
    }

    @Test
    void escapedDelimiterOfMultiCharacterDelimiter() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("::").setEscape('\\').get();
        assertEquals(Arrays.asList(Arrays.asList("a::b", "c")), records("a\\:\\:b::c\n", format));
    }

    @Test
    void multiCharacterDelimiterSplitsFields() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("||").get();
        assertEquals(Arrays.asList(Arrays.asList("a", "b", "c")), records("a||b||c\n", format));
    }

    @Test
    void partialMultiCharacterDelimiterIsData() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("||").get();
        assertEquals(Arrays.asList(Arrays.asList("a|b|c")), records("a|b|c\n", format));
    }

    @Test
    void tabDelimitedFormat() throws IOException {
        assertEquals(Arrays.asList(Arrays.asList("a", "b")), records("a\tb\n", CSVFormat.TDF));
    }

    @Test
    void commentLinesAreSkippedAndRecordedOnNextRecord() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.withCommentMarker('#');
        try (CSVParser parser = CSVParser.parse("#c1\na,b\n#c2\n#c3\nd\n", format)) {
            final List<CSVRecord> list = parser.getRecords();
            assertEquals(2, list.size());
            assertEquals("c1", list.get(0).getComment());
            assertTrue(list.get(0).hasComment());
            assertEquals(Arrays.asList("a", "b"), list.get(0).toList());
            assertEquals("c2\nc3", list.get(1).getComment());
            assertEquals(Arrays.asList("d"), list.get(1).toList());
        }
    }

    @Test
    void recordWithoutCommentHasNoComment() throws IOException {
        final CSVRecord record = firstRecord("a\n", CSVFormat.DEFAULT.withCommentMarker('#'));
        assertNull(record.getComment());
        assertFalse(record.hasComment());
    }

    @Test
    void trailingCommentIsExposedAsTrailerComment() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.withCommentMarker('#');
        try (CSVParser parser = CSVParser.parse("a\n#end\n", format)) {
            assertNull(parser.getTrailerComment());
            assertFalse(parser.hasTrailerComment());
            assertEquals(1, parser.getRecords().size());
            assertEquals("end", parser.getTrailerComment());
            assertTrue(parser.hasTrailerComment());
        }
    }

    @Test
    void commentMarkerInsideFieldIsData() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.withCommentMarker('#');
        assertEquals(Arrays.asList(Arrays.asList("a#b")), records("a#b\n", format));
    }

    @Test
    void surroundingSpacesAreIgnoredWhenConfigured() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.withIgnoreSurroundingSpaces();
        assertEquals(Arrays.asList(Arrays.asList("a", "b")), records(" a , b \n", format));
        assertEquals(Arrays.asList(Arrays.asList("x", "y")), records(" \"x\" ,y\n", format));
    }

    @Test
    void innerSpacesAreKeptWhenSurroundingSpacesIgnored() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.withIgnoreSurroundingSpaces();
        assertEquals(Arrays.asList(Arrays.asList("a b")), records("a b\n", format));
    }

    @Test
    void surroundingSpacesKeptByDefault() throws IOException {
        assertEquals(Arrays.asList(Arrays.asList(" a ", " b")), records(" a , b\n"));
    }

    @Test
    void trimOptionTrimsFieldValues() throws IOException {
        assertEquals(Arrays.asList(Arrays.asList("a", "b")), records(" a , b \n", CSVFormat.DEFAULT.withTrim()));
    }

    @Test
    void nullStringConvertsUnquotedMatchToNull() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.withNullString("NULL");
        assertEquals(Arrays.asList(Arrays.asList(null, "x")), records("NULL,x\n", format));
    }

    @Test
    void quotedNullStringIsNullInDefaultMode() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.withNullString("NULL");
        assertEquals(Arrays.asList(Arrays.asList((String) null)), records("\"NULL\"\n", format));
    }

    @Test
    void quotedNullStringIsLiteralInStrictQuoteMode() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.withNullString("NULL").withQuoteMode(QuoteMode.ALL_NON_NULL);
        assertEquals(Arrays.asList(Arrays.asList("NULL", null)), records("\"NULL\",NULL\n", format));
    }

    @Test
    void emptyUnquotedFieldIsNullInStrictModeWithoutNullString() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.withQuoteMode(QuoteMode.NON_NUMERIC);
        assertEquals(Arrays.asList(Arrays.asList("a", null, "")), records("a,,\"\"\n", format));
    }

    @Test
    void emptyFieldIsEmptyStringInDefaultMode() throws IOException {
        assertEquals(Arrays.asList(Arrays.asList("a", "", "")), records("a,,\n"));
    }

    @Test
    void trailingDelimiterDoesNotAddEmptyLastField() throws IOException {
        assertEquals(Arrays.asList(Arrays.asList("a", "b")), records("a,b,\n", CSVFormat.DEFAULT.withTrailingDelimiter()));
    }

    @Test
    void trailingDelimiterAddsEmptyLastFieldByDefault() throws IOException {
        assertEquals(Arrays.asList(Arrays.asList("a", "b", "")), records("a,b,\n"));
    }

    @Test
    void firstRecordAsHeaderMapsNames() throws IOException {
        try (CSVParser parser = CSVParser.parse("h1,h2\na,b\n1,2\n", CSVFormat.DEFAULT.withFirstRecordAsHeader())) {
            assertEquals(Arrays.asList("h1", "h2"), parser.getHeaderNames());
            final Map<String, Integer> expected = new java.util.LinkedHashMap<>();
            expected.put("h1", 0);
            expected.put("h2", 1);
            assertEquals(expected, parser.getHeaderMap());
            final List<CSVRecord> list = parser.getRecords();
            assertEquals(2, list.size());
            assertEquals("a", list.get(0).get("h1"));
            assertEquals("2", list.get(1).get("h2"));
            // The header record is consumed while the parser is constructed, and the record counter is reset
            // afterwards, so numbering starts at 1 for the first data record.
            assertEquals(1, list.get(0).getRecordNumber());
            assertEquals(2, list.get(1).getRecordNumber());
        }
    }

    @Test
    void headerEnumNamesAreUsedAsMapping() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.withHeader(Header.class);
        try (CSVParser parser = CSVParser.parse("1,2\n", format)) {
            final CSVRecord record = parser.iterator().next();
            assertEquals("1", record.get(Header.A));
            assertEquals("2", record.get(Header.B));
            assertTrue(record.isMapped("A"));
            assertTrue(record.isSet(Header.B.name()));
        }
    }

    @Test
    void explicitHeaderWithoutSkipTreatsFirstLineAsData() throws IOException {
        try (CSVParser parser = CSVParser.parse("1,2\n", CSVFormat.DEFAULT.withHeader("x", "y"))) {
            final CSVRecord record = parser.iterator().next();
            assertEquals("1", record.get("x"));
            assertEquals(Arrays.asList("x", "y"), parser.getHeaderNames());
        }
    }

    @Test
    void explicitHeaderWithSkipConsumesFirstLine() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.withHeader("x", "y").withSkipHeaderRecord();
        try (CSVParser parser = CSVParser.parse("h1,h2\n1,2\n", format)) {
            final List<CSVRecord> list = parser.getRecords();
            assertEquals(1, list.size());
            assertEquals("1", list.get(0).get("x"));
        }
    }

    @Test
    void emptyHeaderArrayReadsHeaderFromFirstRecord() throws IOException {
        try (CSVParser parser = CSVParser.parse("h1,h2\n1,2\n", CSVFormat.DEFAULT.withHeader())) {
            assertEquals(Arrays.asList("h1", "h2"), parser.getHeaderNames());
            assertEquals("2", parser.iterator().next().get("h2"));
        }
    }

    @Test
    void emptyInputWithHeaderHasNoHeaderNames() throws IOException {
        try (CSVParser parser = CSVParser.parse("", CSVFormat.DEFAULT.withFirstRecordAsHeader())) {
            assertTrue(parser.getHeaderNames().isEmpty());
            assertTrue(parser.getHeaderMap().isEmpty());
            assertFalse(parser.iterator().hasNext());
        }
    }

    @Test
    void noHeaderConfiguredGivesNullHeaderMap() throws IOException {
        try (CSVParser parser = CSVParser.parse("a\n", CSVFormat.DEFAULT)) {
            assertNull(parser.getHeaderMap());
            assertTrue(parser.getHeaderNames().isEmpty());
        }
    }

    @Test
    void headerMapIsACopy() throws IOException {
        try (CSVParser parser = CSVParser.parse("a\n", CSVFormat.DEFAULT.withHeader("a"))) {
            parser.getHeaderMap().put("zz", 9);
            assertFalse(parser.getHeaderMap().containsKey("zz"));
            assertEquals(Integer.valueOf(0), parser.getHeaderMap().get("a"));
        }
    }

    @Test
    void headerNamesAreUnmodifiable() throws IOException {
        try (CSVParser parser = CSVParser.parse("a\n", CSVFormat.DEFAULT.withHeader("a"))) {
            assertThrows(UnsupportedOperationException.class, () -> parser.getHeaderNames().add("b"));
        }
    }

    @Test
    void headerCommentIsCaptured() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.withCommentMarker('#').withFirstRecordAsHeader();
        try (CSVParser parser = CSVParser.parse("#hc\nh\nv\n", format)) {
            assertTrue(parser.hasHeaderComment());
            assertEquals("hc", parser.getHeaderComment());
            assertEquals("v", parser.iterator().next().get("h"));
        }
    }

    @Test
    void headerCommentAbsentWhenNoCommentPresent() throws IOException {
        try (CSVParser parser = CSVParser.parse("h\nv\n", CSVFormat.DEFAULT.withFirstRecordAsHeader())) {
            assertFalse(parser.hasHeaderComment());
            assertNull(parser.getHeaderComment());
        }
    }

    @Test
    void blankHeaderIsRejectedByDefault() {
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> CSVParser.parse("a,,b\n", CSVFormat.DEFAULT.withFirstRecordAsHeader()));
        assertTrue(e.getMessage().startsWith("A header name is missing in"));
    }

    @Test
    void blankHeaderIsAllowedWhenConfigured() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setAllowMissingColumnNames(true).setHeader().get();
        try (CSVParser parser = CSVParser.parse("a,,b\n1,2,3\n", format)) {
            assertEquals(3, parser.getHeaderCount());
            assertEquals(Integer.valueOf(1), parser.getHeaderMap().get(""));
            assertEquals("3", parser.iterator().next().get("b"));
        }
    }

    @Test
    void duplicateHeaderNamesAreAllowedByDefault() throws IOException {
        try (CSVParser parser = CSVParser.parse("a,b,a\n1,2,3\n", CSVFormat.DEFAULT.withFirstRecordAsHeader())) {
            assertEquals("3", parser.iterator().next().get("a"));
        }
    }

    @Test
    void duplicateHeaderNamesAreRejectedWhenDisallowed() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW)
                .setHeader().get();
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> CSVParser.parse("a,b,a\n", format));
        assertTrue(e.getMessage().startsWith("The header contains a duplicate name: \"a\""));
    }

    @Test
    void duplicateHeaderNamesAllowedWhenConfigured() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_ALL)
                .setHeader().setSkipHeaderRecord(false).get();
        try (CSVParser parser = CSVParser.parse("a,b,a\n1,2,3\n", format)) {
            assertEquals(Integer.valueOf(2), parser.getHeaderMap().get("a"));
            assertEquals("3", parser.iterator().next().get("a"));
        }
    }

    @Test
    void duplicateBlankHeadersAllowedInAllowEmptyMode() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setAllowMissingColumnNames(true)
                .setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_EMPTY).setHeader().get();
        try (CSVParser parser = CSVParser.parse(",,a\n1,2,3\n", format)) {
            assertEquals(1, parser.getRecords().size());
        }
    }

    @Test
    void duplicateBlankHeadersRejectedInDisallowMode() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setAllowMissingColumnNames(true)
                .setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).setHeader().get();
        assertThrows(IllegalArgumentException.class, () -> CSVParser.parse(",,a\n", format));
    }

    @Test
    void duplicateNonBlankHeadersRejectedInAllowEmptyMode() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_EMPTY).setHeader().get();
        assertThrows(IllegalArgumentException.class, () -> CSVParser.parse("a,a\n", format));
    }

    @Test
    void headerNameLookupCanIgnoreCase() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.withFirstRecordAsHeader().withIgnoreHeaderCase();
        try (CSVParser parser = CSVParser.parse("Name\nvalue\n", format)) {
            assertEquals(Integer.valueOf(0), parser.getHeaderMap().get("NAME"));
            assertEquals("value", parser.iterator().next().get("name"));
        }
    }

    @Test
    void recordNameLookupErrors() throws IOException {
        try (CSVParser parser = CSVParser.parse("a,b,c\n1,2\n", CSVFormat.DEFAULT.withFirstRecordAsHeader())) {
            final CSVRecord record = parser.iterator().next();
            final IllegalArgumentException missing = assertThrows(IllegalArgumentException.class, () -> record.get("zzz"));
            assertEquals("Mapping for zzz not found, expected one of [a, b, c]", missing.getMessage());
            final IllegalArgumentException shortRecord = assertThrows(IllegalArgumentException.class, () -> record.get("c"));
            assertEquals("Index for header 'c' is 2 but CSVRecord only has 2 values!", shortRecord.getMessage());
            assertFalse(record.isConsistent());
            assertFalse(record.isSet("c"));
            assertTrue(record.isSet("b"));
        }
    }

    @Test
    void recordLookupByNameRequiresHeader() throws IOException {
        final CSVRecord record = firstRecord("a\n", CSVFormat.DEFAULT);
        assertThrows(IllegalStateException.class, () -> record.get("a"));
        assertTrue(record.isConsistent());
    }

    @Test
    void maxRowsLimitsParsedRecords() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setMaxRows(2).get();
        assertEquals(Arrays.asList(Arrays.asList("a"), Arrays.asList("b")), records("a\nb\nc\n", format));
    }

    @Test
    void iteratorReportsExhaustion() throws IOException {
        try (CSVParser parser = CSVParser.parse("a\n", CSVFormat.DEFAULT)) {
            final Iterator<CSVRecord> iterator = parser.iterator();
            assertTrue(iterator.hasNext());
            assertTrue(iterator.hasNext());
            assertEquals("a", iterator.next().get(0));
            assertFalse(iterator.hasNext());
            final NoSuchElementException e = assertThrows(NoSuchElementException.class, iterator::next);
            assertEquals("No more CSV records available", e.getMessage());
        }
    }

    @Test
    void iteratorRemoveIsUnsupported() throws IOException {
        try (CSVParser parser = CSVParser.parse("a\n", CSVFormat.DEFAULT)) {
            final Iterator<CSVRecord> iterator = parser.iterator();
            assertThrows(UnsupportedOperationException.class, iterator::remove);
        }
    }

    @Test
    void closedParserStopsIterationWithMessage() throws IOException {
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
    void nextOnClosedParserWithPendingRecordThrows() throws IOException {
        final CSVParser parser = CSVParser.parse("a\n", CSVFormat.DEFAULT);
        final Iterator<CSVRecord> iterator = parser.iterator();
        assertTrue(iterator.hasNext());
        parser.close();
        assertThrows(NoSuchElementException.class, iterator::next);
    }

    @Test
    void recordNumbersAndPositionsAreTracked() throws IOException {
        try (CSVParser parser = CSVParser.parse("a\nbb\n", CSVFormat.DEFAULT)) {
            final List<CSVRecord> list = parser.getRecords();
            assertEquals(1, list.get(0).getRecordNumber());
            assertEquals(2, list.get(1).getRecordNumber());
            assertEquals(0, list.get(0).getCharacterPosition());
            assertEquals(2, list.get(1).getCharacterPosition());
            assertEquals(2, parser.getRecordNumber());
        }
    }

    @Test
    void builderHonoursRecordNumberAndCharacterOffset() throws IOException {
        try (CSVParser parser = CSVParser.builder().setReader(new StringReader("a\nb")).setFormat(CSVFormat.DEFAULT).setRecordNumber(10)
                .setCharacterOffset(100).get()) {
            final CSVRecord record = parser.iterator().next();
            assertEquals(10, record.getRecordNumber());
            assertEquals(100, record.getCharacterPosition());
        }
    }

    @Test
    void builderWithoutFormatUsesDefault() throws IOException {
        try (CSVParser parser = CSVParser.builder().setReader(new StringReader("a,b\n")).get()) {
            assertEquals(Arrays.asList("a", "b"), parser.iterator().next().toList());
        }
    }

    @Test
    void builderByteOffsetIsReportedAndTrackedBytesCount() throws IOException {
        try (CSVParser parser = CSVParser.builder().setReader(new StringReader("a\nb\n")).setFormat(CSVFormat.DEFAULT)
                .setByteOffset(7).get()) {
            assertEquals(7, parser.iterator().next().getBytePosition());
        }
        try (CSVParser parser = CSVParser.builder().setReader(new StringReader("é,x\ny")).setFormat(CSVFormat.DEFAULT)
                .setCharset(StandardCharsets.UTF_8.name()).setTrackBytes(true).get()) {
            final List<CSVRecord> list = parser.getRecords();
            assertEquals(0, list.get(0).getBytePosition());
            assertEquals(5, list.get(1).getBytePosition());
        }
    }

    @Test
    void builderWithNullFormatAndCharsetIsAccepted() throws IOException {
        try (CSVParser parser = CSVParser.builder().setReader(new StringReader("a\n")).setFormat(null).setCharset((java.nio.charset.Charset) null).get()) {
            assertEquals(Arrays.asList("a"), parser.iterator().next().toList());
        }
    }

    @Test
    void deprecatedConstructorsParseAndHonourOffsets() throws IOException {
        try (CSVParser parser = new CSVParser(new StringReader("a,b\n"), CSVFormat.DEFAULT)) {
            assertEquals(Arrays.asList("a", "b"), parser.iterator().next().toList());
        }
        try (CSVParser parser = new CSVParser(new StringReader("a\n"), CSVFormat.DEFAULT, 5, 3)) {
            final CSVRecord record = parser.iterator().next();
            assertEquals(3, record.getRecordNumber());
            assertEquals(5, record.getCharacterPosition());
        }
    }

    @Test
    void deprecatedConstructorRequiresFormat() {
        assertThrows(NullPointerException.class, () -> new CSVParser(new StringReader("a"), null));
        assertThrows(NullPointerException.class, () -> new CSVParser(new StringReader("a"), null, 0, 1));
    }

    @Test
    void streamAndGetRecordsAgree() throws IOException {
        try (CSVParser parser = CSVParser.parse("a\n1\n", CSVFormat.DEFAULT)) {
            assertEquals(Arrays.asList("a", "1"), parser.stream().map(r -> r.get(0)).collect(java.util.stream.Collectors.toList()));
        }
    }

    @Test
    void parsesFromFile() throws IOException {
        final Path file = tempDir.resolve("data.csv");
        Files.write(file, "a,b\n1,2\n".getBytes(StandardCharsets.UTF_8));
        try (CSVParser parser = CSVParser.parse(file.toFile(), StandardCharsets.UTF_8, CSVFormat.DEFAULT)) {
            assertEquals(2, parser.getRecords().size());
        }
        try (CSVParser parser = CSVParser.parse(file, StandardCharsets.UTF_8, CSVFormat.DEFAULT)) {
            assertEquals(Arrays.asList("1", "2"), parser.getRecords().get(1).toList());
        }
    }

    @Test
    void parsesFromUrl() throws IOException {
        final Path file = tempDir.resolve("url.csv");
        Files.write(file, "x,y\n".getBytes(StandardCharsets.UTF_8));
        final URL url = file.toUri().toURL();
        try (CSVParser parser = CSVParser.parse(url, StandardCharsets.UTF_8, CSVFormat.DEFAULT)) {
            assertEquals(Arrays.asList("x", "y"), parser.iterator().next().toList());
        }
    }

    @Test
    void parsesFromInputStreamWithNullCharsetFallsBackToDefault() throws IOException {
        try (CSVParser parser = CSVParser.parse(new ByteArrayInputStream("p,q\n".getBytes(StandardCharsets.US_ASCII)), null,
                CSVFormat.DEFAULT)) {
            assertEquals(Arrays.asList("p", "q"), parser.iterator().next().toList());
        }
    }

    @Test
    void missingFileIsReported() {
        assertThrows(NoSuchFileException.class, () -> CSVParser.parse(tempDir.resolve("missing.csv"), StandardCharsets.UTF_8, CSVFormat.DEFAULT));
    }

    @Test
    void failingHeaderOnFileParseClosesAndReportsError() throws IOException {
        final Path file = tempDir.resolve("dup.csv");
        Files.write(file, "a,a\n".getBytes(StandardCharsets.UTF_8));
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).setHeader().get();
        assertThrows(IllegalArgumentException.class, () -> CSVParser.parse(file, StandardCharsets.UTF_8, format));
    }

    @Test
    void nullArgumentsAreRejectedForSourceFactories() {
        assertThrows(NullPointerException.class, () -> CSVParser.parse((java.io.File) null, StandardCharsets.UTF_8, CSVFormat.DEFAULT));
        assertThrows(NullPointerException.class, () -> CSVParser.parse((Path) null, StandardCharsets.UTF_8, CSVFormat.DEFAULT));
        assertThrows(NullPointerException.class, () -> CSVParser.parse((URL) null, StandardCharsets.UTF_8, CSVFormat.DEFAULT));
        assertThrows(NullPointerException.class, () -> CSVParser.parse((String) null, CSVFormat.DEFAULT));
    }

    @Test
    void lineNumberAdvancesWhileReading() throws IOException {
        try (CSVParser parser = CSVParser.parse("a\nb\nc\n", CSVFormat.DEFAULT)) {
            assertEquals(0, parser.getRecordNumber());
            final Iterator<CSVRecord> iterator = parser.iterator();
            iterator.next();
            assertEquals(1, parser.getRecordNumber());
            assertEquals(1, parser.getCurrentLineNumber());
        }
    }

    @Test
    void packagePrivateHeaderAccessors() throws IOException {
        try (CSVParser parser = CSVParser.parse("a,b\n", CSVFormat.DEFAULT.withFirstRecordAsHeader())) {
            assertEquals(2, parser.getHeaderCount());
            assertEquals(Integer.valueOf(1), parser.getHeaderMapRaw().get("b"));
        }
    }

    @Test
    void trailingDelimiterKeepsQuotedEmptyLastField() throws IOException {
        assertEquals(Arrays.asList(Arrays.asList("a", "")), records("a,\"\"\n", CSVFormat.DEFAULT.withTrailingDelimiter()));
    }

    @Test
    void escapedNullStringMatchIsKeptAsData() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setEscape('\\').setNullString("a,b").get();
        assertEquals(Arrays.asList(Arrays.asList("a,b")), records("a\\,b\n", format));
    }

    @Test
    void emptyUnquotedFieldStaysEmptyWhenNullStringIsSetInStrictMode() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.withNullString("NULL").withQuoteMode(QuoteMode.NON_NUMERIC);
        assertEquals(Arrays.asList(Arrays.asList("a", "", "x")), records("a,,x\n", format));
    }

    @Test
    void skipHeaderOnEmptyInputYieldsNoRecords() throws IOException {
        try (CSVParser parser = CSVParser.parse("", CSVFormat.DEFAULT.withHeader("a").withSkipHeaderRecord())) {
            assertFalse(parser.iterator().hasNext());
            assertEquals(Arrays.asList("a"), parser.getHeaderNames());
        }
    }

    @Test
    void nullHeaderEntriesAreNotMapped() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setAllowMissingColumnNames(true).setHeader("a", null).get();
        try (CSVParser parser = CSVParser.parse("1,2\n", format)) {
            assertEquals(2, parser.getHeaderCount());
            assertEquals(Arrays.asList("a"), parser.getHeaderNames());
            assertEquals(Integer.valueOf(0), parser.getHeaderMap().get("a"));
            assertEquals(1, parser.getHeaderMap().size());
        }
    }

    @Test
    void recordReportsUnmappedNameAsNotMapped() throws IOException {
        try (CSVParser parser = CSVParser.parse("1\n", CSVFormat.DEFAULT.withHeader("a"))) {
            final CSVRecord record = parser.iterator().next();
            assertFalse(record.isMapped("zip"));
        }
    }

    @Test
    void builderOwnedSourcesAreParsedFromPathFileAndUri() throws IOException {
        final Path file = tempDir.resolve("owned.csv");
        Files.write(file, "a,b\n".getBytes(StandardCharsets.UTF_8));
        try (CSVParser parser = CSVParser.builder().setPath(file).setFormat(CSVFormat.DEFAULT).get()) {
            assertEquals(Arrays.asList("a", "b"), parser.iterator().next().toList());
        }
        try (CSVParser parser = CSVParser.builder().setFile(file.toFile()).setFormat(CSVFormat.DEFAULT).get()) {
            assertEquals(Arrays.asList("a", "b"), parser.iterator().next().toList());
        }
        try (CSVParser parser = CSVParser.builder().setURI(file.toUri()).setFormat(CSVFormat.DEFAULT).get()) {
            assertEquals(Arrays.asList("a", "b"), parser.iterator().next().toList());
        }
    }

    @Test
    void builderOwnedSourceIsReleasedWhenConstructionFails() throws IOException {
        final Path file = tempDir.resolve("dup-owned.csv");
        Files.write(file, "a,a\n".getBytes(StandardCharsets.UTF_8));
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).setHeader().get();
        assertThrows(IllegalArgumentException.class, () -> CSVParser.builder().setPath(file).setFormat(format).get());
    }
}
