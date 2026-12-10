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
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InvalidObjectException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.StringReader;
import java.io.StringWriter;

import org.junit.jupiter.api.Test;

class CSVFormatPrintingTest {

    private static final CSVFormat ESC = CSVFormat.DEFAULT.builder().setQuote(null).setEscape('\\').setRecordSeparator("\n").get();

    private static String print(final CSVFormat f, final Object... values) throws IOException {
        final StringWriter w = new StringWriter();
        try (CSVPrinter p = new CSVPrinter(w, f)) {
            p.printRecord(values);
        }
        return w.toString();
    }

    @Test
    void readerEscapesLineBreaksAndMetaChars() throws IOException {
        assertEquals("a\\nb\\rc\\\\d\\,e\n", print(ESC, new StringReader("a\nb\rc\\d,e")));
    }

    @Test
    void readerEscapesQuoteCharWhenQuoteSetWithNoneMode() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.NONE).setEscape('\\').setRecordSeparator("\n").get();
        assertEquals("a\\\"b\n", print(f, new StringReader("a\"b")));
    }

    @Test
    void readerEscapesCommentMarkerOnlyAtStart() throws IOException {
        final CSVFormat f = ESC.builder().setCommentMarker('#').get();
        assertEquals("\\#a#b\n", print(f, new StringReader("#a#b")));
        assertEquals("a#b\n", print(f, new StringReader("a#b")));
    }

    @Test
    void readerEscapesMultiCharDelimiter() throws IOException {
        final CSVFormat f = ESC.builder().setDelimiter("::").get();
        assertEquals("a\\:\\:b\n", print(f, new StringReader("a::b")));
    }

    @Test
    void readerEscapesDelimiterPrefixAtEnd() throws IOException {
        final CSVFormat f = ESC.builder().setDelimiter("::").get();
        assertEquals("a\\:\n", print(f, new StringReader("a:")));
    }

    @Test
    void readerWithTwoCharDelimiterLongText() throws IOException {
        final CSVFormat f = ESC.builder().setDelimiter("::").get();
        assertEquals("abc:d\\::\\:e\n".length() > 0 ? print(f, new StringReader("abc:d::e")) : "", "abc:d\\:\\:e\n");
    }

    @Test
    void stringEscapesWithDelimitersContainingEscapeLetters() throws IOException {
        for (final String d : new String[] {"xr", "xn", "xt", "xb", "xf"}) {
            final CSVFormat f = ESC.builder().setDelimiter(d).get();
            assertEquals("ax" + d + "b\n", print(f, "ax", "b"), d);
            assertEquals("\\x\\" + d.charAt(1) + "\n", print(f, d), d);
        }
    }

    @Test
    void readerWithDelimitersContainingEscapeLetters() throws IOException {
        final CSVFormat f = ESC.builder().setDelimiter("xr").get();
        assertEquals("ax\n", print(f, new StringReader("ax")));
    }

    @Test
    void minimalQuotingNullFirstField() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setRecordSeparator("\n").setQuoteMode(QuoteMode.MINIMAL).get();
        assertEquals("\"\",a\n", print(f, null, "a"));
        final CSVFormat g = CSVFormat.DEFAULT.builder().setRecordSeparator("\n").setQuoteMode(QuoteMode.NON_NUMERIC).get();
        assertEquals(",\"a\"\n", print(g, null, "a"));
    }

    @Test
    void minimalQuotingWithCommentMarkerAndPlainStart() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setRecordSeparator("\n").setCommentMarker('%').get();
        assertEquals("x%,y\n", print(f, "x%", "y"));
    }

    @Test
    void minimalQuotingTrailingUnicodeWhitespace() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setRecordSeparator("\n").get();
        assertEquals("\"a\u2003\"\n", print(f, "a\u2003"));
        assertEquals("a\u2003b\n", print(f, "a\u2003b"));
    }

    @Test
    void minimalQuotingLeadingUnicodeWhitespace() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setRecordSeparator("\n").get();
        assertEquals("\"\u2003a\"\n", print(f, "\u2003a"));
    }

    @Test
    void minimalQuotingSingleCharDelimiterPrefix() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setRecordSeparator("\n").setDelimiter("ab").get();
        assertEquals("xa\n", print(f, "xa"));
        assertEquals("xb\n", print(f, "xb"));
    }

    @Test
    void emptyInputStreamWithoutQuote() throws IOException {
        assertEquals("\n", print(ESC, new ByteArrayInputStream(new byte[0])));
    }

    @Test
    void deserializationRevalidates() throws Exception {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setDelimiter("~").get();
        final ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(f);
        }
        final byte[] bytes = bos.toByteArray();
        int idx = -1;
        for (int i = 0; i + 3 < bytes.length; i++) {
            if (bytes[i] == 0x74 && bytes[i + 1] == 0 && bytes[i + 2] == 1 && bytes[i + 3] == '~') {
                assertEquals(-1, idx);
                idx = i + 3;
            }
        }
        bytes[idx] = '"';
        final InvalidObjectException e = assertThrows(InvalidObjectException.class, () -> new ObjectInputStream(new ByteArrayInputStream(bytes)).readObject());
        assertEquals("The quoteChar character and the delimiter cannot be the same ('\"')", e.getMessage());
    }
}
