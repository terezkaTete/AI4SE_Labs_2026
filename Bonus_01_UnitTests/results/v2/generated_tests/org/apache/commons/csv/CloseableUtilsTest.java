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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.Closeable;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

class CloseableUtilsTest {

    private static final class Res implements Closeable {
        final AtomicInteger closes = new AtomicInteger();
        final Throwable onClose;

        Res(final Throwable onClose) {
            this.onClose = onClose;
        }

        @Override
        public void close() throws IOException {
            closes.incrementAndGet();
            if (onClose instanceof IOException) {
                throw (IOException) onClose;
            }
            if (onClose instanceof RuntimeException) {
                throw (RuntimeException) onClose;
            }
            if (onClose instanceof Error) {
                throw (Error) onClose;
            }
        }
    }

    @Test
    void closeSuppressingAddsSuppressed() {
        final IOException closeFailure = new IOException("close");
        final Exception failure = new Exception("main");
        CloseableUtils.closeSuppressing(new Res(closeFailure), failure);
        assertArrayEquals(new Throwable[] {closeFailure}, failure.getSuppressed());
    }

    @Test
    void closeSuppressingIgnoresSameThrowable() {
        final IOException same = new IOException("same");
        CloseableUtils.closeSuppressing(new Res(same), same);
        assertEquals(0, same.getSuppressed().length);
    }

    @Test
    void closeSuppressingNoFailureOnClose() {
        final Res res = new Res(null);
        final Exception failure = new Exception("main");
        CloseableUtils.closeSuppressing(res, failure);
        assertEquals(1, res.closes.get());
        assertEquals(0, failure.getSuppressed().length);
    }

    @Test
    void closeSuppressingRuntimeAndError() {
        final Exception f1 = new Exception();
        final RuntimeException rt = new IllegalStateException();
        CloseableUtils.closeSuppressing(new Res(rt), f1);
        assertSame(rt, f1.getSuppressed()[0]);
        final Exception f2 = new Exception();
        final Error err = new AssertionError("e");
        CloseableUtils.closeSuppressing(new Res(err), f2);
        assertSame(err, f2.getSuppressed()[0]);
    }

    @Test
    void closeSuppressingNullCloseable() {
        final Exception failure = new Exception();
        CloseableUtils.closeSuppressing(null, failure);
        assertEquals(0, failure.getSuppressed().length);
    }

    @Test
    void closeSuppressingRequiresFailure() {
        final NullPointerException e = assertThrows(NullPointerException.class, () -> CloseableUtils.closeSuppressing(new Res(null), null));
        assertEquals("failure", e.getMessage());
    }

    @Test
    void useRunsActionThenCloses() throws IOException {
        final Res res = new Res(null);
        final AtomicInteger ran = new AtomicInteger();
        CloseableUtils.use(res, r -> {
            assertEquals(0, r.closes.get());
            ran.incrementAndGet();
        });
        assertEquals(1, ran.get());
        assertEquals(1, res.closes.get());
    }

    @Test
    void useRequiresAction() {
        final NullPointerException e = assertThrows(NullPointerException.class, () -> CloseableUtils.use(new Res(null), null));
        assertEquals("action", e.getMessage());
    }

    @Test
    void useClosesAndRethrowsIOException() {
        final Res res = new Res(new IOException("close"));
        final IOException failure = new IOException("action");
        final IOException thrown = assertThrows(IOException.class, () -> CloseableUtils.use(res, r -> {
            throw failure;
        }));
        assertSame(failure, thrown);
        assertEquals(1, res.closes.get());
        assertEquals(1, failure.getSuppressed().length);
    }

    @Test
    void useClosesAndRethrowsRuntimeAndError() {
        final Res res = new Res(null);
        final IllegalStateException rt = new IllegalStateException("rt");
        assertSame(rt, assertThrows(IllegalStateException.class, () -> CloseableUtils.use(res, r -> {
            throw rt;
        })));
        final Error err = new AssertionError("err");
        assertSame(err, assertThrows(AssertionError.class, () -> CloseableUtils.use(res, r -> {
            throw err;
        })));
        assertEquals(2, res.closes.get());
    }

    @Test
    void useCloseFailureAfterSuccessPropagates() {
        final IOException closeFailure = new IOException("close");
        final Res res = new Res(closeFailure);
        assertSame(closeFailure, assertThrows(IOException.class, () -> CloseableUtils.use(res, r -> { })));
        assertTrue(res.closes.get() == 1);
    }
}
