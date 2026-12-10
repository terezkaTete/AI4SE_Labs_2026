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
import java.nio.charset.StandardCharsets;

import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.Test;

class ExtendedBufferedReaderTest {

    /** A reader that never returns more than one character per call, to exercise the multi-read loops. */
    private static final class OneCharReader extends Reader {
        private final String text;
        private int pos;

        OneCharReader(final String text) {
            this.text = text;
        }

        @Override
        public int read(final char[] cbuf, final int off, final int len) {
            if (pos >= text.length()) {
                return -1;
            }
            cbuf[off] = text.charAt(pos++);
            return 1;
        }

        @Override
        public void close() {
            // nothing to release
        }
    }

    private static ExtendedBufferedReader reader(final String s) {
        return new ExtendedBufferedReader(new StringReader(s));
    }

    @Test
    void readReturnsCharactersThenEof() throws IOException {
        final ExtendedBufferedReader r = reader("ab");
        assertEquals('a', r.read());
        assertEquals('b', r.read());
        assertEquals(IOUtils.EOF, r.read());
        assertEquals(IOUtils.EOF, r.getLastChar());
    }

    @Test
    void lastCharTracksMostRecentRead() throws IOException {
        final ExtendedBufferedReader r = reader("xy");
        assertEquals(-2, r.getLastChar());
        r.read();
        assertEquals('x', r.getLastChar());
    }

    @Test
    void positionCountsEveryCharacterIncludingEof() throws IOException {
        final ExtendedBufferedReader r = reader("ab");
        assertEquals(0, r.getPosition());
        r.read();
        r.read();
        assertEquals(2, r.getPosition());
        r.read();
        assertEquals(3, r.getPosition());
    }

    @Test
    void lineNumberCountsLfAndBareCr() throws IOException {
        final ExtendedBufferedReader r = reader("a\nb\rc");
        r.read(); // a
        assertEquals(1, r.getLineNumber());
        r.read(); // LF
        assertEquals(1, r.getLineNumber());
        r.read(); // b
        r.read(); // CR
        assertEquals(2, r.getLineNumber());
        r.read(); // c
        assertEquals(3, r.getLineNumber());
    }

    @Test
    void crLfCountsAsSingleLine() throws IOException {
        final ExtendedBufferedReader r = reader("a\r\nb");
        r.read();
        r.read(); // CR
        assertEquals(1, r.getLineNumber());
        r.read(); // LF after CR is not a new line
        assertEquals(1, r.getLineNumber());
        r.read(); // b
        assertEquals(2, r.getLineNumber());
    }

    @Test
    void lineNumberIncrementsOnEofAfterContent() throws IOException {
        final ExtendedBufferedReader r = reader("a");
        r.read();
        r.read(); // EOF
        assertEquals(1, r.getLineNumber());
    }

    @Test
    void lineNumberNotIncrementedOnEofAfterNewline() throws IOException {
        final ExtendedBufferedReader r = reader("a\n");
        r.read();
        r.read();
        assertEquals(1, r.getLineNumber());
        assertEquals(IOUtils.EOF, r.read());
        assertEquals(1, r.getLineNumber());
    }

    @Test
    void readArrayFillsBufferAndUpdatesState() throws IOException {
        final ExtendedBufferedReader r = reader("hello");
        final char[] buf = new char[10];
        assertEquals(5, r.read(buf, 0, 10));
        assertArrayEquals(new char[] { 'h', 'e', 'l', 'l', 'o', 0, 0, 0, 0, 0 }, buf);
        assertEquals(5, r.getPosition());
        assertEquals('o', r.getLastChar());
    }

    @Test
    void readArrayWithZeroLengthReturnsZero() throws IOException {
        final ExtendedBufferedReader r = reader("abc");
        assertEquals(0, r.read(new char[3], 0, 0));
        assertEquals(0, r.getPosition());
    }

    @Test
    void readArrayAtEndOfInputReturnsEofAndSetsLastChar() throws IOException {
        final ExtendedBufferedReader r = reader("");
        assertEquals(IOUtils.EOF, r.read(new char[4], 0, 4));
        assertEquals(IOUtils.EOF, r.getLastChar());
    }

    @Test
    void readArrayLoopsUntilRequestedLengthIsFilled() throws IOException {
        final ExtendedBufferedReader r = new ExtendedBufferedReader(new OneCharReader("abcdef"));
        final char[] buf = new char[4];
        assertEquals(4, r.read(buf, 0, 4));
        assertEquals("abcd", new String(buf));
        assertEquals(4, r.getPosition());
    }

    @Test
    void readArrayStopsWhenUnderlyingReaderEndsEarly() throws IOException {
        final ExtendedBufferedReader r = new ExtendedBufferedReader(new OneCharReader("ab"));
        final char[] buf = new char[5];
        assertEquals(2, r.read(buf, 0, 5));
        assertEquals("ab", new String(buf, 0, 2));
    }

    @Test
    void readArrayCountsLineBreaksAcrossChunks() throws IOException {
        final ExtendedBufferedReader r = new ExtendedBufferedReader(new OneCharReader("a\nb\r\nc\rd"));
        final char[] buf = new char[8];
        assertEquals(8, r.read(buf, 0, 8));
        assertEquals(4, r.getLineNumber());
    }

    @Test
    void readArrayLfAfterCrInPreviousReadIsNotCounted() throws IOException {
        final ExtendedBufferedReader r = reader("\r\nx");
        assertEquals('\r', r.read());
        assertEquals(1, r.getLineNumber());
        final char[] buf = new char[2];
        assertEquals(2, r.read(buf, 0, 2));
        assertEquals("\nx", new String(buf));
        assertEquals(2, r.getLineNumber());
    }

    @Test
    void peekDoesNotConsumeCharacters() throws IOException {
        final ExtendedBufferedReader r = reader("abc");
        final char[] buf = new char[2];
        assertEquals(2, r.peek(buf));
        assertEquals("ab", new String(buf));
        assertEquals(0, r.getPosition());
        assertEquals('a', r.read());
        assertEquals(1, r.getPosition());
    }

    @Test
    void peekWithZeroLengthReturnsZero() throws IOException {
        assertEquals(0, reader("abc").peek(new char[0]));
    }

    @Test
    void peekAtEndOfInputReturnsEof() throws IOException {
        assertEquals(IOUtils.EOF, reader("").peek(new char[3]));
    }

    @Test
    void peekReturnsFewerCharactersWhenInputIsShort() throws IOException {
        final ExtendedBufferedReader r = reader("x");
        final char[] buf = new char[3];
        assertEquals(1, r.peek(buf));
        assertEquals('x', buf[0]);
    }

    @Test
    void peekWithSingleCharacterSeesNextCharacterOnly() throws IOException {
        final ExtendedBufferedReader r = reader("q");
        assertEquals('q', r.peek());
        assertEquals('q', r.read());
    }

    @Test
    void readLineSplitsOnLfCrAndCrLf() throws IOException {
        final ExtendedBufferedReader r = reader("a\r\nb\rc\nd");
        assertEquals("a", r.readLine());
        assertEquals("b", r.readLine());
        assertEquals("c", r.readLine());
        assertEquals("d", r.readLine());
        assertNull(r.readLine());
    }

    @Test
    void readLineOnEmptyInputReturnsNull() throws IOException {
        assertNull(reader("").readLine());
    }

    @Test
    void readLineReturnsEmptyStringForBlankLine() throws IOException {
        final ExtendedBufferedReader r = reader("\n\n");
        assertEquals("", r.readLine());
        assertEquals("", r.readLine());
        assertNull(r.readLine());
    }

    @Test
    void markAndResetRestoreAllState() throws IOException {
        final ExtendedBufferedReader r = reader("a\nbc");
        r.read();
        r.read(); // LF, line count now 1
        r.mark(10);
        final long lineAtMark = r.getLineNumber();
        final long posAtMark = r.getPosition();
        r.read();
        r.read();
        r.reset();
        assertEquals(lineAtMark, r.getLineNumber());
        assertEquals(posAtMark, r.getPosition());
        assertEquals('\n', r.getLastChar());
        assertEquals('b', r.read());
    }

    @Test
    void closeMarksReaderAsEofAndClosesUnderlying() throws IOException {
        final ExtendedBufferedReader r = reader("abc");
        r.read();
        r.close();
        assertEquals(IOUtils.EOF, r.getLastChar());
    }

    @Test
    void bytesReadIsZeroWithoutCharsetTracking() throws IOException {
        final ExtendedBufferedReader r = reader("héllo");
        r.read(new char[5], 0, 5);
        assertEquals(0, r.getBytesRead());
    }

    @Test
    void bytesReadTracksUtf8SingleReads() throws IOException {
        final ExtendedBufferedReader r = new ExtendedBufferedReader(new StringReader("aé"), StandardCharsets.UTF_8, true);
        r.read();
        assertEquals(1, r.getBytesRead());
        r.read();
        assertEquals(3, r.getBytesRead());
    }

    @Test
    void bytesReadTracksUtf8ArrayReads() throws IOException {
        final ExtendedBufferedReader r = new ExtendedBufferedReader(new StringReader("aé"), StandardCharsets.UTF_8, true);
        r.read(new char[2], 0, 2);
        assertEquals(3, r.getBytesRead());
    }

    @Test
    void bytesReadCountsSurrogatePairAsFourBytes() throws IOException {
        final String emoji = "😀"; // U+1F600, 4 bytes in UTF-8
        final ExtendedBufferedReader r = new ExtendedBufferedReader(new StringReader(emoji), StandardCharsets.UTF_8, true);
        r.read();
        assertEquals(0, r.getBytesRead());
        r.read();
        assertEquals(4, r.getBytesRead());
    }

    @Test
    void bytesReadCountsSurrogatePairInArrayRead() throws IOException {
        final String text = "x😀";
        final ExtendedBufferedReader r = new ExtendedBufferedReader(new StringReader(text), StandardCharsets.UTF_8, true);
        r.read(new char[3], 0, 3);
        assertEquals(5, r.getBytesRead());
    }

    @Test
    void bytesReadSubtractsByteOrderMarkForUtf16() throws IOException {
        final ExtendedBufferedReader r = new ExtendedBufferedReader(new StringReader("ab"), StandardCharsets.UTF_16, true);
        r.read();
        r.read();
        assertEquals(4, r.getBytesRead());
    }

    @Test
    void loneLowSurrogateIsRejectedWhenTrackingBytes() {
        final ExtendedBufferedReader r = new ExtendedBufferedReader(new StringReader("\uDC00"), StandardCharsets.UTF_8, true);
        assertThrows(CharacterCodingException.class, r::read);
    }

    @Test
    void bytesReadRestoredOnReset() throws IOException {
        final ExtendedBufferedReader r = new ExtendedBufferedReader(new StringReader("éé"), StandardCharsets.UTF_8, true);
        r.read();
        r.mark(10);
        final long mark = r.getBytesRead();
        r.read();
        r.reset();
        assertEquals(mark, r.getBytesRead());
    }

    @Test
    void lineNumberOfFreshReaderIsZero() {
        assertEquals(0, reader("abc").getLineNumber());
    }

    @Test
    void readingEofRepeatedlyKeepsEofState() throws IOException {
        final ExtendedBufferedReader r = reader("");
        assertEquals(IOUtils.EOF, r.read());
        assertEquals(IOUtils.EOF, r.read());
        assertEquals(2, r.getPosition());
    }

    @Test
    void eofAfterCarriageReturnDoesNotCountAnotherLine() throws IOException {
        final ExtendedBufferedReader r = reader("a\r");
        r.read();
        r.read(); // CR
        assertEquals(1, r.getLineNumber());
        assertEquals(IOUtils.EOF, r.read());
        assertEquals(1, r.getLineNumber());
    }

    @Test
    void readArrayAtEofWithByteTrackingCountsNoBytes() throws IOException {
        final ExtendedBufferedReader r = new ExtendedBufferedReader(new StringReader(""), StandardCharsets.UTF_8, true);
        assertEquals(IOUtils.EOF, r.read(new char[2], 0, 2));
        assertEquals(0, r.getBytesRead());
    }

}
