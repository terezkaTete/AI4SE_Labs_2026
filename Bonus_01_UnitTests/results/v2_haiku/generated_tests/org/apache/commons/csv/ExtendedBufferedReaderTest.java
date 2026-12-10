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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class ExtendedBufferedReaderTest {

    private static ExtendedBufferedReader reader(final String s) {
        return new ExtendedBufferedReader(new StringReader(s));
    }

    private static ExtendedBufferedReader readerWithBytes(final String s, final Charset charset) {
        return new ExtendedBufferedReader(new StringReader(s), charset, true);
    }

    @Test
    void readReturnsCharactersThenEof() throws IOException {
        final ExtendedBufferedReader r = reader("ab");
        assertEquals('a', r.read());
        assertEquals('a', r.getLastChar());
        assertEquals('b', r.read());
        assertEquals(-1, r.read());
        assertEquals(-1, r.getLastChar());
    }

    @Test
    void positionCountsEveryCharacterRead() throws IOException {
        final ExtendedBufferedReader r = reader("abc");
        assertEquals(0, r.getPosition());
        r.read();
        r.read();
        assertEquals(2, r.getPosition());
        final char[] buf = new char[5];
        assertEquals(1, r.read(buf, 0, 5));
        assertEquals(3, r.getPosition());
    }

    @Test
    void lineNumberCountsLfCrAndCrlf() throws IOException {
        final ExtendedBufferedReader r = reader("a\nb\rc\r\nd");
        assertEquals(0, r.getLineNumber());
        r.read(); // a
        assertEquals(1, r.getLineNumber());
        r.read(); // LF ends line 1
        assertEquals(1, r.getLineNumber());
        r.read(); // b
        assertEquals(2, r.getLineNumber());
        r.read(); // CR ends line 2
        assertEquals(2, r.getLineNumber());
        r.read(); // c
        assertEquals(3, r.getLineNumber());
        r.read(); // CR ends line 3
        r.read(); // LF belongs to the CRLF pair, so it is not a new line
        assertEquals(3, r.getLineNumber());
        r.read(); // d
        assertEquals(4, r.getLineNumber());
    }

    @Test
    void bulkReadCountsLineBreaksInBuffer() throws IOException {
        final ExtendedBufferedReader r = reader("a\nb\rc");
        final char[] buf = new char[5];
        assertEquals(5, r.read(buf, 0, 5));
        assertEquals("a\nb\rc", new String(buf));
        assertEquals('c', r.getLastChar());
        // LF and CR each start a new line; the last line is still open.
        assertEquals(3, r.getLineNumber());
    }

    @Test
    void bulkReadWithZeroLengthReturnsZero() throws IOException {
        final ExtendedBufferedReader r = reader("abc");
        assertEquals(0, r.read(new char[3], 0, 0));
        assertEquals(0, r.getPosition());
    }

    @Test
    void bulkReadAtEndOfStreamReturnsEofAndSetsLastChar() throws IOException {
        final ExtendedBufferedReader r = reader("");
        assertEquals(-1, r.read(new char[4], 0, 4));
        assertEquals(-1, r.getLastChar());
    }

    @Test
    void peekDoesNotConsumeCharacter() throws IOException {
        final ExtendedBufferedReader r = reader("ab");
        assertEquals('a', r.peek());
        assertEquals('a', r.read());
    }

    @Test
    void peekArrayReturnsAvailableCharactersWithoutConsuming() throws IOException {
        final ExtendedBufferedReader r = reader("abc");
        final char[] buf = new char[2];
        assertEquals(2, r.peek(buf));
        assertArrayEquals(new char[] { 'a', 'b' }, buf);
        assertEquals('a', r.read());
        assertEquals('b', r.read());
    }

    @Test
    void peekArrayWithZeroLengthReturnsZero() throws IOException {
        assertEquals(0, reader("abc").peek(new char[0]));
    }

    @Test
    void peekArrayAtEndOfStreamReturnsEof() throws IOException {
        assertEquals(-1, reader("").peek(new char[3]));
    }

    @Test
    void peekArrayReturnsShortCountWhenStreamIsShorter() throws IOException {
        final ExtendedBufferedReader r = reader("x");
        final char[] buf = new char[3];
        assertEquals(1, r.peek(buf));
        assertEquals('x', buf[0]);
        assertEquals('\0', buf[1]);
    }

    @Test
    void readLineSplitsOnLfCrAndCrlf() throws IOException {
        final ExtendedBufferedReader r = reader("one\ntwo\rthree\r\nfour");
        assertEquals("one", r.readLine());
        assertEquals("two", r.readLine());
        assertEquals("three", r.readLine());
        assertEquals("four", r.readLine());
        assertNull(r.readLine());
    }

    @Test
    void readLineReturnsEmptyStringForBlankLine() throws IOException {
        final ExtendedBufferedReader r = reader("\n\nx");
        assertEquals("", r.readLine());
        assertEquals("", r.readLine());
        assertEquals("x", r.readLine());
    }

    @Test
    void readLineOnEmptyStreamReturnsNull() throws IOException {
        assertNull(reader("").readLine());
    }

    @Test
    void markAndResetRestoreLineNumberAndPosition() throws IOException {
        final ExtendedBufferedReader r = reader("a\nb\nc");
        r.read();
        r.read();
        r.mark(10);
        final long lineAtMark = r.getLineNumber();
        final long positionAtMark = r.getPosition();
        assertEquals('b', r.read());
        assertEquals('\n', r.read());
        r.reset();
        assertEquals(lineAtMark, r.getLineNumber());
        assertEquals(positionAtMark, r.getPosition());
        assertEquals('b', r.read());
    }

    @Test
    void closeMarksReaderAsEndOfFile() throws IOException {
        final ExtendedBufferedReader r = reader("abc");
        r.read();
        r.close();
        assertEquals(-1, r.getLastChar());
    }

    @Test
    void bytesAreNotTrackedWithoutCharset() throws IOException {
        final ExtendedBufferedReader r = reader("abc");
        while (r.read() != -1) {
            // drain the reader
        }
        assertEquals(0, r.getBytesRead());
    }

    @Test
    void bytesAreTrackedForMultiByteUtf8Characters() throws IOException {
        // 'é' encodes to two bytes in UTF-8; ',' and 'a' to one byte each.
        final ExtendedBufferedReader r = readerWithBytes("é,a", StandardCharsets.UTF_8);
        r.read();
        assertEquals(2, r.getBytesRead());
        r.read();
        r.read();
        assertEquals(4, r.getBytesRead());
        assertEquals(-1, r.read());
        assertEquals(4, r.getBytesRead());
    }

    @Test
    void bytesAreTrackedForBulkReads() throws IOException {
        final ExtendedBufferedReader r = readerWithBytes("é,a", StandardCharsets.UTF_8);
        final char[] buf = new char[3];
        assertEquals(3, r.read(buf, 0, 3));
        assertEquals(4, r.getBytesRead());
    }

    @Test
    void surrogatePairIsCountedAsOneCodePoint() throws IOException {
        // U+1F600 is a surrogate pair in Java and four bytes in UTF-8.
        final ExtendedBufferedReader r = readerWithBytes("😀", StandardCharsets.UTF_8);
        r.read();
        assertEquals(0, r.getBytesRead());
        r.read();
        assertEquals(4, r.getBytesRead());
    }

    @Test
    void byteCountExcludesByteOrderMarkOfUtf16() throws IOException {
        final ExtendedBufferedReader r = readerWithBytes("ab", StandardCharsets.UTF_16);
        r.read();
        r.read();
        assertEquals(4, r.getBytesRead());
    }

    @Test
    void unpairedLowSurrogateIsRejectedWhenTrackingBytes() {
        final ExtendedBufferedReader r = readerWithBytes("\uDC00", StandardCharsets.UTF_8);
        assertThrows(CharacterCodingException.class, r::read);
    }

    /** A source that delivers one character per read call, like a socket or pipe. */
    private static final class ChunkedReader extends Reader {
        private final String data;
        private int pos;

        ChunkedReader(final String data) {
            this.data = data;
        }

        @Override
        public int read(final char[] buf, final int off, final int len) {
            if (pos >= data.length()) {
                return -1;
            }
            buf[off] = data.charAt(pos++);
            return 1;
        }

        @Override
        public void close() {
            pos = data.length();
        }
    }

    @Test
    void bulkReadKeepsReadingUntilBufferIsFullOrSourceEnds() throws IOException {
        final ExtendedBufferedReader r = new ExtendedBufferedReader(new ChunkedReader("ab"));
        final char[] buf = new char[5];
        assertEquals(2, r.read(buf, 0, 5));
        assertEquals("ab", new String(buf, 0, 2));
    }

    @Test
    void crLfSplitAcrossBulkReadsCountsOneLineBreak() throws IOException {
        final ExtendedBufferedReader r = new ExtendedBufferedReader(new ChunkedReader("a\r\nb"));
        final char[] buf = new char[2];
        assertEquals(2, r.read(buf, 0, 2)); // "a\r"
        assertEquals(1, r.getLineNumber());
        assertEquals(2, r.read(buf, 0, 2)); // "\nb"
        assertEquals(2, r.getLineNumber());
    }

    @Test
    void bulkReadAtEndOfStreamLeavesByteCountUnchanged() throws IOException {
        final ExtendedBufferedReader r = readerWithBytes("", StandardCharsets.UTF_8);
        assertEquals(-1, r.read(new char[3], 0, 3));
        assertEquals(0, r.getBytesRead());
    }

    @Test
    void endOfInputCountsAsLineWhenNoLineBreakFollows() throws IOException {
        final ExtendedBufferedReader r = reader("a");
        r.read();
        assertEquals(-1, r.read());
        assertEquals(1, r.getLineNumber());
    }

    @Test
    void endOfInputAfterCarriageReturnDoesNotCountAnotherLine() throws IOException {
        final ExtendedBufferedReader r = reader("a\r");
        r.read();
        r.read();
        assertEquals(-1, r.read());
        assertEquals(1, r.getLineNumber());
    }

    @Test
    void crLfInsideOneBulkReadCountsOneLineBreak() throws IOException {
        final ExtendedBufferedReader r = reader("a\r\nb");
        final char[] buf = new char[4];
        assertEquals(4, r.read(buf, 0, 4));
        assertEquals(2, r.getLineNumber());
    }

    @Test
    void utf16SurrogatePairBytesExcludeByteOrderMark() throws IOException {
        final ExtendedBufferedReader r = readerWithBytes("😀", StandardCharsets.UTF_16);
        r.read();
        r.read();
        assertEquals(4, r.getBytesRead());
    }

    @Test
    void repeatedReadAfterEndOfStreamKeepsReturningEof() throws IOException {
        final ExtendedBufferedReader r = reader("a");
        assertEquals('a', r.read());
        assertEquals(-1, r.read());
        assertEquals(-1, r.read());
        assertEquals(-1, r.getLastChar());
    }
}
