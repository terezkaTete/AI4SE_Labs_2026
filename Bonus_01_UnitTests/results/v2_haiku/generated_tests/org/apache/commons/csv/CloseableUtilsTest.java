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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.Closeable;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class CloseableUtilsTest {

    /** A closeable that records whether it was closed and can be told to fail on close. */
    private static final class RecordingCloseable implements Closeable {
        private final RuntimeException closeFailure;
        private final IOException closeIoFailure;
        private boolean closed;

        RecordingCloseable() {
            this(null, null);
        }

        RecordingCloseable(final IOException closeIoFailure, final RuntimeException closeFailure) {
            this.closeIoFailure = closeIoFailure;
            this.closeFailure = closeFailure;
        }

        @Override
        public void close() throws IOException {
            closed = true;
            if (closeIoFailure != null) {
                throw closeIoFailure;
            }
            if (closeFailure != null) {
                throw closeFailure;
            }
        }
    }

    @Test
    void useRunsActionThenClosesResource() throws IOException {
        final RecordingCloseable resource = new RecordingCloseable();
        final List<Object> seen = new ArrayList<>();
        CloseableUtils.use(resource, seen::add);
        assertEquals(1, seen.size());
        assertSame(resource, seen.get(0));
        assertTrue(resource.closed);
    }

    @Test
    void useRejectsNullAction() {
        final RecordingCloseable resource = new RecordingCloseable();
        final NullPointerException e = assertThrows(NullPointerException.class,
                () -> CloseableUtils.use(resource, null));
        assertEquals("action", e.getMessage());
        assertFalse(resource.closed);
    }

    @Test
    void useClosesResourceAndRethrowsWhenActionFails() {
        final RecordingCloseable resource = new RecordingCloseable();
        final IOException failure = new IOException("boom");
        final IOException thrown = assertThrows(IOException.class, () -> CloseableUtils.use(resource, ignored -> {
            throw failure;
        }));
        assertSame(failure, thrown);
        assertTrue(resource.closed);
        assertEquals(0, failure.getSuppressed().length);
    }

    @Test
    void useAddsCloseFailureAsSuppressedWhenActionFails() {
        final IOException closeFailure = new IOException("close");
        final RecordingCloseable resource = new RecordingCloseable(closeFailure, null);
        final IOException failure = new IOException("action");
        final IOException thrown = assertThrows(IOException.class, () -> CloseableUtils.use(resource, ignored -> {
            throw failure;
        }));
        assertSame(failure, thrown);
        assertEquals(1, failure.getSuppressed().length);
        assertSame(closeFailure, failure.getSuppressed()[0]);
    }

    @Test
    void useDoesNotSuppressFailureThatIsTheSameInstance() {
        final IOException failure = new IOException("same");
        final RecordingCloseable resource = new RecordingCloseable(failure, null);
        final IOException thrown = assertThrows(IOException.class, () -> CloseableUtils.use(resource, ignored -> {
            throw failure;
        }));
        assertSame(failure, thrown);
        assertEquals(0, failure.getSuppressed().length);
    }

    @Test
    void useThrowsCloseFailureWhenActionSucceeds() {
        final IOException closeFailure = new IOException("close only");
        final RecordingCloseable resource = new RecordingCloseable(closeFailure, null);
        final IOException thrown = assertThrows(IOException.class, () -> CloseableUtils.use(resource, ignored -> {
            // action succeeds
        }));
        assertSame(closeFailure, thrown);
        assertTrue(resource.closed);
    }

    @Test
    void closeSuppressingAddsRuntimeCloseFailureToFailure() {
        final RuntimeException closeFailure = new IllegalStateException("close");
        final RecordingCloseable resource = new RecordingCloseable(null, closeFailure);
        final IOException failure = new IOException("primary");
        CloseableUtils.closeSuppressing(resource, failure);
        assertTrue(resource.closed);
        assertEquals(1, failure.getSuppressed().length);
        assertSame(closeFailure, failure.getSuppressed()[0]);
    }

    @Test
    void closeSuppressingAddsErrorCloseFailureToFailure() {
        final AssertionError closeFailure = new AssertionError("close error");
        final Closeable resource = () -> {
            throw closeFailure;
        };
        final IOException failure = new IOException("primary");
        CloseableUtils.closeSuppressing(resource, failure);
        assertEquals(1, failure.getSuppressed().length);
        assertSame(closeFailure, failure.getSuppressed()[0]);
    }

    @Test
    void closeSuppressingWithCleanCloseLeavesFailureUntouched() {
        final RecordingCloseable resource = new RecordingCloseable();
        final IOException failure = new IOException("primary");
        CloseableUtils.closeSuppressing(resource, failure);
        assertTrue(resource.closed);
        assertEquals(0, failure.getSuppressed().length);
        assertEquals("primary", failure.getMessage());
    }

    @Test
    void closeSuppressingToleratesNullCloseable() {
        final IOException failure = new IOException("primary");
        CloseableUtils.closeSuppressing(null, failure);
        assertEquals(0, failure.getSuppressed().length);
    }

    @Test
    void closeSuppressingRejectsNullFailure() {
        final RecordingCloseable resource = new RecordingCloseable();
        final NullPointerException e = assertThrows(NullPointerException.class,
                () -> CloseableUtils.closeSuppressing(resource, null));
        assertEquals("failure", e.getMessage());
    }

    @Test
    void constructorIsPrivate() throws Exception {
        final Constructor<CloseableUtils> constructor = CloseableUtils.class.getDeclaredConstructor();
        assertTrue(Modifier.isPrivate(constructor.getModifiers()));
        constructor.setAccessible(true);
        assertNotNull(constructor.newInstance());
    }
}
