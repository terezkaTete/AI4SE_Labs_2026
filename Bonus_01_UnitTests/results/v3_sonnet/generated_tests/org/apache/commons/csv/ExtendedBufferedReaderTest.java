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
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class ExtendedBufferedReaderTest {

    private static ExtendedBufferedReader of(final String s) {
        return new ExtendedBufferedReader(new StringReader(s));
    }

    @Test
    void initialState() throws IOException {
        try (ExtendedBufferedReader r = of("a")) {
            assertEquals(Constants.UNDEFINED, r.getLastChar());
            assertEquals(0, r.getLineNumber());
            assertEquals(0, r.getPosition());
            assertEquals(0, r.getBytesRead());
        }
    }

    @Test
    void readTracksLastCharAndPosition() throws IOException {
        try (ExtendedBufferedReader r = of("ab")) {
            assertEquals('a', r.read());
            assertEquals('a', r.getLastChar());
            assertEquals(1, r.getPosition());
            assertEquals(1, r.getLineNumber());
            assertEquals('b', r.read());
            assertEquals(2, r.getPosition());
            assertEquals(-1, r.read());
            assertEquals(-1, r.getLastChar());
            assertEquals(3, r.getPosition());
            assertEquals(1, r.getLineNumber());
        }
    }

    @Test
    void lineNumbersForLfCrAndCrLf() throws IOException {
        try (ExtendedBufferedReader r = of("a\nb\rc\r\nd")) {
            assertEquals('a', r.read());
            assertEquals(1, r.getLineNumber());
            assertEquals('\n', r.read());
            assertEquals(1, r.getLineNumber());
            assertEquals('b', r.read());
            assertEquals(2, r.getLineNumber());
            assertEquals('\r', r.read());
            assertEquals(2, r.getLineNumber());
            assertEquals('c', r.read());
            assertEquals(3, r.getLineNumber());
            assertEquals('\r', r.read());
            assertEquals(3, r.getLineNumber());
            assertEquals('\n', r.read());
            assertEquals(3, r.getLineNumber());
            assertEquals('d', r.read());
            assertEquals(4, r.getLineNumber());
            assertEquals(-1, r.read());
            assertEquals(4, r.getLineNumber());
        }
    }

    @Test
    void eofAfterNonEolCountsLine() throws IOException {
        try (ExtendedBufferedReader r = of("")) {
            assertEquals(-1, r.read());
            assertEquals(1, r.getLineNumber());
            assertEquals(-1, r.read());
            assertEquals(1, r.getLineNumber());
        }
    }

    @Test
    void eofAfterEolDoesNotCountLine() throws IOException {
        try (ExtendedBufferedReader r = of("a\n")) {
            r.read();
            r.read();
            assertEquals(1, r.getLineNumber());
            assertEquals(-1, r.read());
            assertEquals(1, r.getLineNumber());
        }
        try (ExtendedBufferedReader r = of("a\r")) {
            r.read();
            r.read();
            assertEquals(-1, r.read());
            assertEquals(1, r.getLineNumber());
        }
    }

    @Test
    void peekCharDoesNotConsume() throws IOException {
        try (ExtendedBufferedReader r = of("xy")) {
            assertEquals('x', r.peek());
            assertEquals('x', r.read());
            assertEquals('y', r.peek());
        }
    }

    @Test
    void peekArray() throws IOException {
        try (ExtendedBufferedReader r = of("abc")) {
            final char[] buf = new char[2];
            assertEquals(2, r.peek(buf));
            assertArrayEquals(new char[] {'a', 'b'}, buf);
            assertEquals(0, r.getPosition());
            assertEquals('a', r.read());
            final char[] big = new char[5];
            assertEquals(2, r.peek(big));
            assertEquals('b', big[0]);
            assertEquals('c', big[1]);
            assertEquals(0, r.peek(new char[0]));
            r.read();
            r.read();
            assertEquals(-1, r.peek(new char[2]));
        }
    }

    @Test
    void readArray() throws IOException {
        try (ExtendedBufferedReader r = of("ab\ncd\r\nef")) {
            final char[] buf = new char[10];
            assertEquals(0, r.read(buf, 0, 0));
            assertEquals(4, r.read(buf, 2, 4));
            assertEquals('a', buf[2]);
            assertEquals('b', buf[3]);
            assertEquals('\n', buf[4]);
            assertEquals('c', buf[5]);
            assertEquals(4, r.getPosition());
            assertEquals('c', r.getLastChar());
            assertEquals(2, r.getLineNumber());
        }
    }

    @Test
    void readArrayLineCounting() throws IOException {
        try (ExtendedBufferedReader r = of("a\r\nb\rc\nd")) {
            final char[] buf = new char[20];
            assertEquals(8, r.read(buf, 0, 20));
            assertEquals('d', r.getLastChar());
            assertEquals(4, r.getLineNumber());
            assertEquals(-1, r.read(buf, 0, 20));
            assertEquals(-1, r.getLastChar());
        }
    }

    @Test
    void readArrayLfAfterCrFromPreviousRead() throws IOException {
        try (ExtendedBufferedReader r = of("a\r\nb")) {
            final char[] buf = new char[4];
            assertEquals(2, r.read(buf, 0, 2));
            assertEquals(1, r.getLineNumber());
            assertEquals(1, r.read(buf, 0, 1));
            assertEquals('\n', buf[0]);
            assertEquals(1, r.getLineNumber());
        }
    }

    @Test
    void readArrayLfWithoutCrCountsLine() throws IOException {
        try (ExtendedBufferedReader r = of("\n\nb")) {
            final char[] buf = new char[3];
            assertEquals(3, r.read(buf, 0, 3));
            assertEquals(3, r.getLineNumber());
        }
    }

    @Test
    void readArrayKeepsReadingUntilFull() throws IOException {
        final Reader chunky = new Reader() {
            private final String data = "abcdef";
            private int pos;

            @Override
            public int read(final char[] cbuf, final int off, final int len) {
                if (pos >= data.length()) {
                    return -1;
                }
                cbuf[off] = data.charAt(pos++);
                return 1;
            }

            @Override
            public boolean ready() {
                return false;
            }

            @Override
            public void close() {
            }
        };
        try (ExtendedBufferedReader r = new ExtendedBufferedReader(chunky)) {
            final char[] buf = new char[4];
            assertEquals(4, r.read(buf, 0, 4));
            assertArrayEquals(new char[] {'a', 'b', 'c', 'd'}, buf);
            assertEquals(4, r.getPosition());
            assertEquals(2, r.read(buf, 0, 4));
            assertEquals(-1, r.read(buf, 0, 4));
        }
    }

    @Test
    void readLine() throws IOException {
        try (ExtendedBufferedReader r = of("one\ntwo\r\nthree\rfour\n\nlast")) {
            assertEquals("one", r.readLine());
            assertEquals("two", r.readLine());
            assertEquals("three", r.readLine());
            assertEquals("four", r.readLine());
            assertEquals("", r.readLine());
            assertEquals("last", r.readLine());
            assertNull(r.readLine());
        }
    }

    @Test
    void readLineEmptyInput() throws IOException {
        try (ExtendedBufferedReader r = of("")) {
            assertNull(r.readLine());
        }
    }

    @Test
    void markAndResetRestoreState() throws IOException {
        try (ExtendedBufferedReader r = of("a\nbc")) {
            r.read();
            r.mark(10);
            r.read();
            r.read();
            assertEquals(3, r.getPosition());
            assertEquals(2, r.getLineNumber());
            r.reset();
            assertEquals(1, r.getPosition());
            assertEquals('a', r.getLastChar());
            assertEquals(1, r.getLineNumber());
            assertEquals('\n', r.read());
        }
    }

    @Test
    void resetRestoresBytesRead() throws IOException {
        try (ExtendedBufferedReader r = new ExtendedBufferedReader(new StringReader("abc"), StandardCharsets.UTF_8, true)) {
            r.read();
            r.mark(10);
            r.read();
            assertEquals(2, r.getBytesRead());
            r.reset();
            assertEquals(1, r.getBytesRead());
        }
    }

    @Test
    void closeSetsLastCharToEof() throws IOException {
        final ExtendedBufferedReader r = of("abc");
        r.read();
        r.close();
        assertEquals(-1, r.getLastChar());
        assertEquals(true, r.isClosed());
    }

    @Test
    void bytesReadUtf8() throws IOException {
        try (ExtendedBufferedReader r = new ExtendedBufferedReader(new StringReader("aé€😀"), StandardCharsets.UTF_8, true)) {
            assertEquals('a', r.read());
            assertEquals(1, r.getBytesRead());
            r.read();
            assertEquals(3, r.getBytesRead());
            r.read();
            assertEquals(6, r.getBytesRead());
            r.read();
            assertEquals(6, r.getBytesRead());
            r.read();
            assertEquals(10, r.getBytesRead());
            r.read();
            assertEquals(10, r.getBytesRead());
        }
    }

    @Test
    void bytesReadUtf16SubtractsBom() throws IOException {
        try (ExtendedBufferedReader r = new ExtendedBufferedReader(new StringReader("ab"), StandardCharsets.UTF_16, true)) {
            r.read();
            assertEquals(2, r.getBytesRead());
            r.read();
            assertEquals(4, r.getBytesRead());
        }
    }

    @Test
    void bytesReadNotTrackedWhenDisabled() throws IOException {
        try (ExtendedBufferedReader r = new ExtendedBufferedReader(new StringReader("ab"), StandardCharsets.UTF_8, false)) {
            r.read();
            assertEquals(0, r.getBytesRead());
        }
        try (ExtendedBufferedReader r = new ExtendedBufferedReader(new StringReader("ab"), null, true)) {
            r.read();
            assertEquals(0, r.getBytesRead());
        }
    }

    @Test
    void bytesReadArray() throws IOException {
        try (ExtendedBufferedReader r = new ExtendedBufferedReader(new StringReader("aé😀b"), StandardCharsets.UTF_8, true)) {
            final char[] buf = new char[10];
            assertEquals(5, r.read(buf, 0, 10));
            assertEquals(8, r.getBytesRead());
            assertEquals(5, r.getPosition());
            assertEquals(-1, r.read(buf, 0, 10));
            assertEquals(8, r.getBytesRead());
        }
    }

    @Test
    void bytesReadArrayContinuesSurrogatePairAcrossReads() throws IOException {
        try (ExtendedBufferedReader r = new ExtendedBufferedReader(new StringReader("😀"), StandardCharsets.UTF_8, true)) {
            final char[] buf = new char[2];
            assertEquals(1, r.read(buf, 0, 1));
            assertEquals(0, r.getBytesRead());
            assertEquals(1, r.read(buf, 0, 1));
            assertEquals(4, r.getBytesRead());
        }
    }

    @Test
    void loneLowSurrogateFails() throws IOException {
        try (ExtendedBufferedReader r = new ExtendedBufferedReader(new StringReader("a\uDE00"), StandardCharsets.UTF_8, true)) {
            r.read();
            assertThrows(java.nio.charset.CharacterCodingException.class, r::read);
        }
    }

    @Test
    void unencodableCharacterInBomMeasurement() throws IOException {
        // US-ASCII cannot encode 'a' twice differently; BOM length is 0.
        try (ExtendedBufferedReader r = new ExtendedBufferedReader(new StringReader("ab"), StandardCharsets.US_ASCII, true)) {
            r.read();
            r.read();
            assertEquals(2, r.getBytesRead());
        }
    }

    @Test
    void bomMeasurementFailureMeansNoBom() throws IOException {
        final java.nio.charset.Charset odd = new java.nio.charset.Charset("x-odd", null) {
            @Override
            public boolean contains(final java.nio.charset.Charset cs) {
                return false;
            }

            @Override
            public java.nio.charset.CharsetDecoder newDecoder() {
                return StandardCharsets.UTF_8.newDecoder();
            }

            @Override
            public java.nio.charset.CharsetEncoder newEncoder() {
                return new java.nio.charset.CharsetEncoder(this, 1f, 1f, new byte[] {'?'}) {
                    @Override
                    protected java.nio.charset.CoderResult encodeLoop(final java.nio.CharBuffer in, final java.nio.ByteBuffer out) {
                        return java.nio.charset.CoderResult.unmappableForLength(1);
                    }
                };
            }
        };
        try (ExtendedBufferedReader r = new ExtendedBufferedReader(new StringReader("a"), odd, true)) {
            assertThrows(java.nio.charset.CharacterCodingException.class, r::read);
        }
    }
}
