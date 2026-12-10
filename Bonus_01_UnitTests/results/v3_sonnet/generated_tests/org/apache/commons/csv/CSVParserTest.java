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
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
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
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CSVParserTest {

    private static List<List<String>> parse(final CSVFormat f, final String s) throws IOException {
        final List<List<String>> out = new ArrayList<>();
        try (CSVParser p = CSVParser.parse(s, f)) {
            for (final CSVRecord r : p) {
                out.add(r.toList());
            }
        }
        return out;
    }

    private static List<String> row(final String... v) {
        return Arrays.asList(v);
    }

    @Test
    void parsesBasicRecords() throws IOException {
        assertEquals(Arrays.asList(row("a", "b"), row("c", "d")), parse(CSVFormat.DEFAULT, "a,b\r\nc,d"));
        assertEquals(Arrays.asList(row("a", "b"), row("c", "d")), parse(CSVFormat.DEFAULT, "a,b\nc,d\n"));
        assertEquals(Arrays.asList(row("a", ""), row("", "")), parse(CSVFormat.DEFAULT, "a,\n,"));
        assertEquals(Collections.emptyList(), parse(CSVFormat.DEFAULT, ""));
        assertEquals(Arrays.asList(row("a\nb", "c\"d")), parse(CSVFormat.DEFAULT, "\"a\nb\",\"c\"\"d\""));
    }

    @Test
    void trailingDelimiter() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setTrailingDelimiter(true).get();
        assertEquals(Arrays.asList(row("a", "b")), parse(f, "a,b,\n"));
        assertEquals(Arrays.asList(row("a", "b")), parse(f, "a,b,"));
        assertEquals(Arrays.asList(row("a", "b", "")), parse(f, "a,b,\"\"\n"));
        assertEquals(Arrays.asList(row("a", "")), parse(f, "a,,\n"));
    }

    @Test
    void trim() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setTrim(true).get();
        assertEquals(Arrays.asList(row("a", "b c", "")), parse(f, " a ,  b c\t,  "));
        assertEquals(Arrays.asList(row(" a ")), parse(CSVFormat.DEFAULT, " a "));
    }

    @Test
    void nullStringHandling() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setNullString("NULL").get();
        assertEquals(Arrays.asList(Arrays.asList(null, "x", "")), parse(f, "NULL,x,"));
        assertEquals(Arrays.asList(Arrays.asList("\\NULL")), parse(f.builder().setEscape('\\').get(), "\\NULL"));
        final CSVFormat esc = CSVFormat.DEFAULT.builder().setNullString("!").setCommentMarker('!').setEscape('\\').get();
        assertEquals(Arrays.asList(Arrays.asList("a", (String) null)), parse(esc, "a,!"));
        assertEquals(Arrays.asList(Arrays.asList("a", "!")), parse(esc, "a,\\!"));
    }

    @Test
    void nullStringWithStrictQuoteMode() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setNullString("NULL").setQuoteMode(QuoteMode.ALL_NON_NULL).get();
        assertEquals(Arrays.asList(Arrays.asList("NULL", null)), parse(f, "\"NULL\",NULL"));
        final CSVFormat g = CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.NON_NUMERIC).get();
        assertEquals(Arrays.asList(Arrays.asList(null, "", "a")), parse(g, ",\"\",a"));
        final CSVFormat h = CSVFormat.DEFAULT.builder().setNullString("N").setQuoteMode(QuoteMode.NON_NUMERIC).get();
        assertEquals(Arrays.asList(Arrays.asList("", "x")), parse(h, "\"\",x"));
        assertEquals(Arrays.asList(Arrays.asList("")), parse(CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.MINIMAL).get(), "\"\""));
        assertEquals(Arrays.asList(Arrays.asList("")), parse(CSVFormat.DEFAULT.builder().setIgnoreEmptyLines(false).setQuoteMode(QuoteMode.ALL).get(), "\"\""));
    }

    @Test
    void emptyUnquotedWithMinimalModeIsEmptyString() throws IOException {
        assertEquals(Arrays.asList(row("", "")), parse(CSVFormat.DEFAULT, ","));
    }

    @Test
    void headerFromFirstRecord() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get();
        try (CSVParser p = CSVParser.parse("a,b\n1,2\n3,4", f)) {
            assertEquals(Arrays.asList("a", "b"), p.getHeaderNames());
            final Map<String, Integer> map = p.getHeaderMap();
            assertEquals(Integer.valueOf(0), map.get("a"));
            assertEquals(Integer.valueOf(1), map.get("b"));
            assertEquals(2, map.size());
            assertEquals(2, p.getHeaderCount());
            final List<CSVRecord> records = p.getRecords();
            assertEquals(2, records.size());
            assertEquals("1", records.get(0).get("a"));
            assertEquals(1, records.get(0).getRecordNumber());
            assertEquals(2, records.get(1).getRecordNumber());
            assertEquals(2, p.getRecordNumber());
        }
    }

    @Test
    void headerFromFirstRecordIsNotSkippedFlagIgnored() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader().get();
        try (CSVParser p = CSVParser.parse("a,b\n1,2", f)) {
            assertEquals(1, p.getRecords().size());
        }
    }

    @Test
    void headerFromFormatWithSkip() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader("x", "y").setSkipHeaderRecord(true).get();
        try (CSVParser p = CSVParser.parse("a,b\n1,2", f)) {
            assertEquals(Arrays.asList("x", "y"), p.getHeaderNames());
            final List<CSVRecord> rs = p.getRecords();
            assertEquals(1, rs.size());
            assertEquals("1", rs.get(0).get("x"));
        }
    }

    @Test
    void headerFromFormatWithoutSkip() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader("x", "y").get();
        try (CSVParser p = CSVParser.parse("a,b\n1,2", f)) {
            assertEquals(2, p.getRecords().size());
        }
    }

    @Test
    void headerEmptyInput() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader().get();
        try (CSVParser p = CSVParser.parse("", f)) {
            assertEquals(Collections.emptyList(), p.getHeaderNames());
            assertEquals(Collections.emptyMap(), p.getHeaderMap());
            assertEquals(0, p.getHeaderCount());
        }
        final CSVFormat g = CSVFormat.DEFAULT.builder().setHeader("a").setSkipHeaderRecord(true).get();
        try (CSVParser p = CSVParser.parse("", g)) {
            assertEquals(Arrays.asList("a"), p.getHeaderNames());
            assertNull(p.getHeaderComment());
        }
    }

    @Test
    void noHeader() throws IOException {
        try (CSVParser p = CSVParser.parse("a", CSVFormat.DEFAULT)) {
            assertNull(p.getHeaderMap());
            assertNull(p.getHeaderMapRaw());
            assertEquals(Collections.emptyList(), p.getHeaderNames());
            assertThrows(UnsupportedOperationException.class, () -> p.getHeaderNames().add("x"));
        }
    }

    @Test
    void headerMapIsACopy() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader("b", "a").get();
        try (CSVParser p = CSVParser.parse("", f)) {
            final Map<String, Integer> m = p.getHeaderMap();
            m.clear();
            assertEquals(2, p.getHeaderMap().size());
            assertEquals(Arrays.asList("b", "a"), new ArrayList<>(p.getHeaderMap().keySet()));
        }
    }

    @Test
    void ignoreHeaderCase() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader("Abc").setIgnoreHeaderCase(true).get();
        try (CSVParser p = CSVParser.parse("1", f)) {
            assertEquals("1", p.nextRecord().get("aBC"));
            assertEquals(Integer.valueOf(0), p.getHeaderMap().get("ABC"));
        }
        final CSVFormat g = CSVFormat.DEFAULT.builder().setHeader("Abc").get();
        try (CSVParser p = CSVParser.parse("1", g)) {
            assertNull(p.getHeaderMap().get("abc"));
        }
    }

    @Test
    void missingHeaderNameRejected() {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader().get();
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> CSVParser.parse("a,,c", f));
        assertEquals("A header name is missing in [a, , c]", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> CSVParser.parse("a, ,c", f));
    }

    @Test
    void missingHeaderNameAllowed() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader().setAllowMissingColumnNames(true).get();
        try (CSVParser p = CSVParser.parse("a,,c", f)) {
            assertEquals(Arrays.asList("a", "", "c"), p.getHeaderNames());
            assertEquals(3, p.getHeaderCount());
        }
    }

    @Test
    void duplicateHeaders() throws IOException {
        final CSVFormat disallow = CSVFormat.DEFAULT.builder().setHeader().setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get();
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> CSVParser.parse("a,b,a", disallow));
        assertTrue(e.getMessage().startsWith("The header contains a duplicate name: \"a\" in [a, b, a]."), e.getMessage());
        try (CSVParser p = CSVParser.parse("a,b,a", CSVFormat.DEFAULT.builder().setHeader().get())) {
            assertEquals(Integer.valueOf(2), p.getHeaderMap().get("a"));
            assertEquals(Arrays.asList("a", "b", "a"), p.getHeaderNames());
        }
    }

    @Test
    void duplicateEmptyHeaders() throws IOException {
        final CSVFormat allowEmpty = CSVFormat.DEFAULT.builder().setHeader().setAllowMissingColumnNames(true)
                .setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_EMPTY).get();
        try (CSVParser p = CSVParser.parse("a,,", allowEmpty)) {
            assertEquals(3, p.getHeaderCount());
        }
        assertThrows(IllegalArgumentException.class, () -> CSVParser.parse("a,a", allowEmpty));
        final CSVFormat disallow = allowEmpty.builder().setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get();
        assertThrows(IllegalArgumentException.class, () -> CSVParser.parse("a,,", disallow));
    }

    @Test
    void nullHeaderEntryIsSkippedInMap() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader("a", null).setAllowMissingColumnNames(true).get();
        try (CSVParser p = CSVParser.parse("1,2", f)) {
            assertEquals(Arrays.asList("a"), p.getHeaderNames());
            assertEquals(1, p.getHeaderMap().size());
            assertEquals(2, p.getHeaderCount());
            assertTrue(p.nextRecord().isConsistent());
        }
    }

    @Test
    void comments() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setCommentMarker('#').setHeader().setSkipHeaderRecord(true).get();
        try (CSVParser p = CSVParser.parse("#hc\nh1,h2\n1,2\n#t1\n#t2\n", f)) {
            assertTrue(p.hasHeaderComment());
            assertEquals("hc", p.getHeaderComment());
            assertFalse(p.hasTrailerComment());
            assertNull(p.getTrailerComment());
            assertEquals(1, p.getRecords().size());
            assertTrue(p.hasTrailerComment());
            assertEquals("t1\nt2", p.getTrailerComment());
        }
    }

    @Test
    void headerCommentWithSuppliedHeader() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setCommentMarker('#').setHeader("a").setSkipHeaderRecord(true).get();
        try (CSVParser p = CSVParser.parse("#c\nx\ny", f)) {
            assertEquals("c", p.getHeaderComment());
            assertEquals(1, p.getRecords().size());
        }
    }

    @Test
    void positionsAndLineNumbers() throws IOException {
        try (CSVParser p = CSVParser.parse("a,b\nc,d\n", CSVFormat.DEFAULT)) {
            assertEquals(0, p.getRecordNumber());
            assertEquals(0, p.getCurrentLineNumber());
            assertNull(p.getFirstEndOfLine());
            final CSVRecord r1 = p.nextRecord();
            assertEquals(1, p.getRecordNumber());
            assertEquals(1, p.getCurrentLineNumber());
            assertEquals("\n", p.getFirstEndOfLine());
            assertEquals(0, r1.getCharacterPosition());
            assertEquals(4, p.nextRecord().getCharacterPosition());
            assertNull(p.nextRecord());
            assertEquals(2, p.getRecordNumber());
        }
    }

    @Test
    void offsetsFromBuilder() throws IOException {
        try (CSVParser p = CSVParser.builder().setReader(new StringReader("a\nb")).setFormat(CSVFormat.DEFAULT)
                .setCharacterOffset(100).setRecordNumber(5).get()) {
            final CSVRecord r = p.nextRecord();
            assertEquals(5, r.getRecordNumber());
            assertEquals(100, r.getCharacterPosition());
            assertEquals(100, r.getBytePosition());
            assertEquals(102, p.nextRecord().getCharacterPosition());
            assertEquals(6, p.getRecordNumber());
        }
        try (CSVParser p = CSVParser.builder().setReader(new StringReader("a\nb")).setFormat(CSVFormat.DEFAULT)
                .setCharacterOffset(100).setByteOffset(7).get()) {
            final CSVRecord r = p.nextRecord();
            assertEquals(7, r.getBytePosition());
            assertEquals(100, r.getCharacterPosition());
            assertEquals(1, r.getRecordNumber());
        }
    }

    @Test
    void trackBytes() throws IOException {
        try (CSVParser p = CSVParser.builder().setReader(new StringReader("é\n€\n")).setCharset(StandardCharsets.UTF_8).setTrackBytes(true)
                .setFormat(CSVFormat.DEFAULT).setByteOffset(10).get()) {
            assertEquals(10, p.nextRecord().getBytePosition());
            assertEquals(13, p.nextRecord().getBytePosition());
        }
    }

    @Test
    void builderDefaultsToDefaultFormat() throws IOException {
        try (CSVParser p = CSVParser.builder().setReader(new StringReader("a;b,c")).get()) {
            assertEquals(row("a;b", "c"), p.nextRecord().toList());
        }
    }

    @Test
    void builderCopiesFormat() throws IOException {
        final CSVParser.Builder b = CSVParser.builder().setReader(new StringReader("x")).setFormat(null);
        try (CSVParser p = b.get()) {
            assertEquals(row("x"), p.nextRecord().toList());
        }
    }

    @Test
    void iteratorContract() throws IOException {
        try (CSVParser p = CSVParser.parse("a\nb", CSVFormat.DEFAULT)) {
            final Iterator<CSVRecord> it = p.iterator();
            assertSame(it, p.iterator());
            assertTrue(it.hasNext());
            assertTrue(it.hasNext());
            assertEquals("a", it.next().get(0));
            assertEquals("b", it.next().get(0));
            assertFalse(it.hasNext());
            final NoSuchElementException e = assertThrows(NoSuchElementException.class, it::next);
            assertEquals("No more CSV records available", e.getMessage());
            assertThrows(UnsupportedOperationException.class, it::remove);
        }
    }

    @Test
    void iteratorNextWithoutHasNext() throws IOException {
        try (CSVParser p = CSVParser.parse("a\nb", CSVFormat.DEFAULT)) {
            final Iterator<CSVRecord> it = p.iterator();
            assertEquals("a", it.next().get(0));
            assertEquals("b", it.next().get(0));
        }
    }

    @Test
    void iteratorAfterClose() throws IOException {
        final CSVParser p = CSVParser.parse("a\nb", CSVFormat.DEFAULT);
        final Iterator<CSVRecord> it = p.iterator();
        assertFalse(p.isClosed());
        p.close();
        assertTrue(p.isClosed());
        assertFalse(it.hasNext());
        final NoSuchElementException e = assertThrows(NoSuchElementException.class, it::next);
        assertEquals("CSVParser has been closed", e.getMessage());
    }

    @Test
    void maxRows() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setMaxRows(2).get();
        assertEquals(Arrays.asList(row("a"), row("b")), parse(f, "a\nb\nc\nd"));
        assertEquals(Arrays.asList(row("a")), parse(f, "a"));
        assertEquals(4, parse(CSVFormat.DEFAULT.builder().setMaxRows(0).get(), "a\nb\nc\nd").size());
        try (CSVParser p = CSVParser.parse("a\nb\nc", f)) {
            assertEquals(2, p.stream().count());
        }
    }

    @Test
    void stream() throws IOException {
        try (CSVParser p = CSVParser.parse("a,b\nc,d", CSVFormat.DEFAULT)) {
            assertEquals(Arrays.asList("a", "c"), p.stream().map(r -> r.get(0)).collect(java.util.stream.Collectors.toList()));
        }
    }

    @Test
    void ioExceptionInIteratorIsUnchecked() throws IOException {
        final Reader failing = new Reader() {
            private int calls;

            @Override
            public int read(final char[] cbuf, final int off, final int len) throws IOException {
                if (calls++ == 0) {
                    cbuf[off] = 'a';
                    return 1;
                }
                throw new IOException("boom");
            }

            @Override
            public void close() {
            }
        };
        try (CSVParser p = CSVParser.parse(failing, CSVFormat.DEFAULT)) {
            final Iterator<CSVRecord> it = p.iterator();
            assertThrows(UncheckedIOException.class, it::hasNext);
        }
    }

    @Test
    void unterminatedQuoteThrowsFromGetRecords() throws IOException {
        try (CSVParser p = CSVParser.parse("\"abc", CSVFormat.DEFAULT)) {
            final UncheckedIOException e = assertThrows(UncheckedIOException.class, p::getRecords);
            assertTrue(e.getCause() instanceof CSVException);
        }
    }

    @Test
    void invalidTokenType() throws IOException {
        try (CSVParser p = CSVParser.parse("a", CSVFormat.DEFAULT)) {
            assertEquals(row("a"), p.nextRecord().toList());
        }
    }

    @Test
    void staticFactoriesNullChecks() {
        assertThrows(NullPointerException.class, () -> CSVParser.parse((String) null, CSVFormat.DEFAULT));
        assertThrows(NullPointerException.class, () -> CSVParser.parse((File) null, StandardCharsets.UTF_8, CSVFormat.DEFAULT));
        assertThrows(NullPointerException.class, () -> CSVParser.parse((Path) null, StandardCharsets.UTF_8, CSVFormat.DEFAULT));
        assertThrows(NullPointerException.class, () -> CSVParser.parse((URL) null, StandardCharsets.UTF_8, CSVFormat.DEFAULT));
    }

    @Test
    @SuppressWarnings("deprecation")
    void deprecatedConstructors() throws IOException {
        assertThrows(NullPointerException.class, () -> new CSVParser(new StringReader("a"), null));
        try (CSVParser p = new CSVParser(new StringReader("a\nb"), CSVFormat.DEFAULT)) {
            assertEquals(1, p.nextRecord().getRecordNumber());
        }
        try (CSVParser p = new CSVParser(new StringReader("a\nb"), CSVFormat.DEFAULT, 10, 3)) {
            final CSVRecord r = p.nextRecord();
            assertEquals(3, r.getRecordNumber());
            assertEquals(10, r.getCharacterPosition());
            assertEquals(10, r.getBytePosition());
        }
    }

    @Test
    void parseInputStream() throws IOException {
        final InputStream in = new ByteArrayInputStream("é,b".getBytes(StandardCharsets.UTF_8));
        try (CSVParser p = CSVParser.parse(in, StandardCharsets.UTF_8, CSVFormat.DEFAULT)) {
            assertEquals(row("é", "b"), p.nextRecord().toList());
        }
    }

    @Test
    void parseFileAndPath(@TempDir final Path dir) throws IOException {
        final Path path = dir.resolve("a.csv");
        Files.write(path, "a,b\n1,2".getBytes(StandardCharsets.UTF_8));
        try (CSVParser p = CSVParser.parse(path, StandardCharsets.UTF_8, CSVFormat.DEFAULT)) {
            assertEquals(2, p.getRecords().size());
        }
        try (CSVParser p = CSVParser.parse(path.toFile(), StandardCharsets.UTF_8, CSVFormat.DEFAULT)) {
            assertEquals(2, p.getRecords().size());
        }
        try (CSVParser p = CSVParser.parse(path.toUri().toURL(), StandardCharsets.UTF_8, CSVFormat.DEFAULT)) {
            assertEquals(2, p.getRecords().size());
        }
        try (CSVParser p = CSVFormat.DEFAULT.parse(new StringReader("q"))) {
            assertEquals(row("q"), p.nextRecord().toList());
        }
    }

    @Test
    void parseMissingPathFails(@TempDir final Path dir) {
        assertThrows(IOException.class, () -> CSVParser.parse(dir.resolve("nope.csv"), StandardCharsets.UTF_8, CSVFormat.DEFAULT));
    }

    @Test
    void parseClosesStreamWhenHeaderInvalid(@TempDir final Path dir) throws IOException {
        final Path path = dir.resolve("a.csv");
        Files.write(path, "a,a".getBytes(StandardCharsets.UTF_8));
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader().setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get();
        assertThrows(IllegalArgumentException.class, () -> CSVParser.parse(path, StandardCharsets.UTF_8, f));
        Files.delete(path); // would fail on some platforms if still open
    }

    @Test
    void parserBuilderFromPathClosesReaderOnFailure(@TempDir final Path dir) throws IOException {
        final Path path = dir.resolve("a.csv");
        Files.write(path, "a,a".getBytes(StandardCharsets.UTF_8));
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader().setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get();
        assertThrows(IllegalArgumentException.class, () -> CSVParser.builder().setPath(path).setFormat(f).get());
        assertThrows(IllegalArgumentException.class, () -> CSVParser.builder().setFile(path.toFile()).setFormat(f).get());
        assertThrows(IllegalArgumentException.class, () -> CSVParser.builder().setURI(path.toUri()).setFormat(f).get());
        try (CSVParser p = CSVParser.builder().setPath(path).setFormat(CSVFormat.DEFAULT).get()) {
            assertEquals(row("a", "a"), p.nextRecord().toList());
        }
    }

    @Test
    void parserBuilderWithReaderDoesNotCloseOnFailure() throws IOException {
        final boolean[] closed = {false};
        final Reader r = new StringReader("a,a") {
            @Override
            public void close() {
                closed[0] = true;
                super.close();
            }
        };
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader().setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get();
        assertThrows(IllegalArgumentException.class, () -> CSVParser.builder().setReader(r).setFormat(f).get());
        assertFalse(closed[0]);
    }

    @Test
    void closeClosesReader() throws IOException {
        final boolean[] closed = {false};
        final Reader r = new StringReader("a") {
            @Override
            public void close() {
                closed[0] = true;
                super.close();
            }
        };
        CSVParser.parse(r, CSVFormat.DEFAULT).close();
        assertTrue(closed[0]);
    }

    @Test
    void valuesArrayEqualsOnRecord() throws IOException {
        try (CSVParser p = CSVParser.parse("a,b", CSVFormat.DEFAULT)) {
            assertArrayEquals(new String[] {"a", "b"}, p.nextRecord().values());
        }
    }

    @Test
    void emptyLinesKept() throws IOException {
        assertEquals(Arrays.asList(row("a"), row(""), row("b")), parse(CSVFormat.RFC4180, "a\n\nb"));
    }

    @Test
    void excelTrailingData() throws IOException {
        assertEquals(Arrays.asList(row("ab", "c")), parse(CSVFormat.EXCEL, "\"a\"b,c"));
        assertEquals(Arrays.asList(row("abc")), parse(CSVFormat.EXCEL, "\"abc"));
    }

    @Test
    void headerCommentAbsent() throws IOException {
        try (CSVParser p = CSVParser.parse("a", CSVFormat.DEFAULT)) {
            assertFalse(p.hasHeaderComment());
            assertNull(p.getHeaderComment());
        }
    }
}
