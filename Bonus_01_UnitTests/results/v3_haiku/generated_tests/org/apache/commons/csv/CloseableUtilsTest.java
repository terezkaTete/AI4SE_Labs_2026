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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.Closeable;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

import org.apache.commons.io.function.IOConsumer;
import org.junit.jupiter.api.Test;

class CloseableUtilsTest {

    /** A Closeable that counts close calls and optionally throws on close. */
    private static final class TrackingCloseable implements Closeable {
        private final AtomicInteger closeCount = new AtomicInteger();
        private final RuntimeException closeFailure;
        private final IOException closeIoFailure;

        TrackingCloseable(final IOException closeIoFailure, final RuntimeException closeFailure) {
            this.closeIoFailure = closeIoFailure;
            this.closeFailure = closeFailure;
        }

        @Override
        public void close() throws IOException {
            closeCount.incrementAndGet();
            if (closeIoFailure != null) {
                throw closeIoFailure;
            }
            if (closeFailure != null) {
                throw closeFailure;
            }
        }
    }

    @Test
    void closeSuppressingClosesResource() {
        final TrackingCloseable closeable = new TrackingCloseable(null, null);
        final IOException failure = new IOException("boom");
        CloseableUtils.closeSuppressing(closeable, failure);
        assertEquals(1, closeable.closeCount.get());
        assertEquals(0, failure.getSuppressed().length);
    }

    @Test
    void closeSuppressingAddsCloseIOExceptionAsSuppressed() {
        final IOException closeFailure = new IOException("close failed");
        final IOException failure = new IOException("boom");
        CloseableUtils.closeSuppressing(new TrackingCloseable(closeFailure, null), failure);
        assertEquals(1, failure.getSuppressed().length);
        assertSame(closeFailure, failure.getSuppressed()[0]);
    }

    @Test
    void closeSuppressingAddsRuntimeCloseFailureAsSuppressed() {
        final IllegalStateException closeFailure = new IllegalStateException("close runtime");
        final IOException failure = new IOException("boom");
        CloseableUtils.closeSuppressing(new TrackingCloseable(null, closeFailure), failure);
        assertEquals(1, failure.getSuppressed().length);
        assertSame(closeFailure, failure.getSuppressed()[0]);
    }

    @Test
    void closeSuppressingIgnoresCloseFailureThatIsTheSameInstance() {
        final IOException same = new IOException("same");
        CloseableUtils.closeSuppressing(new TrackingCloseable(same, null), same);
        assertEquals(0, same.getSuppressed().length);
    }

    @Test
    void closeSuppressingRejectsNullFailure() {
        final NullPointerException e = assertThrows(NullPointerException.class,
                () -> CloseableUtils.closeSuppressing(new TrackingCloseable(null, null), null));
        assertEquals("failure", e.getMessage());
    }

    @Test
    void closeSuppressingToleratesNullResource() {
        CloseableUtils.closeSuppressing(null, new IOException("boom"));
    }

    @Test
    void useRunsActionAndClosesResource() throws IOException {
        final TrackingCloseable closeable = new TrackingCloseable(null, null);
        final AtomicInteger actionCount = new AtomicInteger();
        CloseableUtils.use(closeable, c -> {
            assertSame(closeable, c);
            actionCount.incrementAndGet();
        });
        assertEquals(1, actionCount.get());
        assertEquals(1, closeable.closeCount.get());
    }

    @Test
    void useWithNullResourceRunsActionOnly() throws IOException {
        final AtomicInteger actionCount = new AtomicInteger();
        CloseableUtils.use(null, c -> actionCount.incrementAndGet());
        assertEquals(1, actionCount.get());
    }

    @Test
    void useRejectsNullAction() {
        final NullPointerException e = assertThrows(NullPointerException.class,
                () -> CloseableUtils.use(new TrackingCloseable(null, null), null));
        assertEquals("action", e.getMessage());
    }

    @Test
    void useRethrowsActionIOExceptionAfterClosing() {
        final TrackingCloseable closeable = new TrackingCloseable(null, null);
        final IOException action = new IOException("action");
        final IOException thrown = assertThrows(IOException.class, () -> CloseableUtils.use(closeable, c -> {
            throw action;
        }));
        assertSame(action, thrown);
        assertEquals(1, closeable.closeCount.get());
        assertEquals(0, action.getSuppressed().length);
    }

    @Test
    void useRethrowsActionRuntimeExceptionWithSuppressedCloseFailure() {
        final IOException closeFailure = new IOException("close");
        final TrackingCloseable closeable = new TrackingCloseable(closeFailure, null);
        final IllegalArgumentException action = new IllegalArgumentException("action");
        final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> CloseableUtils.use(closeable, c -> {
            throw action;
        }));
        assertSame(action, thrown);
        assertEquals(1, action.getSuppressed().length);
        assertSame(closeFailure, action.getSuppressed()[0]);
    }

    @Test
    void useRethrowsActionErrorAfterClosing() {
        final TrackingCloseable closeable = new TrackingCloseable(null, null);
        final AssertionError action = new AssertionError("action");
        final AssertionError thrown = assertThrows(AssertionError.class, () -> CloseableUtils.use(closeable, c -> {
            throw action;
        }));
        assertSame(action, thrown);
        assertEquals(1, closeable.closeCount.get());
    }

    @Test
    void useSurfacesCloseFailureOnSuccessfulAction() {
        final IOException closeFailure = new IOException("close");
        final TrackingCloseable closeable = new TrackingCloseable(closeFailure, null);
        final IOException thrown = assertThrows(IOException.class, () -> CloseableUtils.use(closeable, c -> {
            // no-op action
        }));
        assertSame(closeFailure, thrown);
    }

    @Test
    void utilityConstructorIsPrivate() throws Exception {
        final java.lang.reflect.Constructor<CloseableUtils> constructor = CloseableUtils.class.getDeclaredConstructor();
        assertTrue(java.lang.reflect.Modifier.isPrivate(constructor.getModifiers()));
    }

    @Test
    void consumerTypeIsAcceptedAsAction() throws IOException {
        final IOConsumer<Closeable> consumer = c -> { };
        CloseableUtils.use(new TrackingCloseable(null, null), consumer);
    }
}
