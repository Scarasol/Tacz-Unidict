package com.scarasol.tud.util.data;

import com.scarasol.tud.api.data.SearchableModData;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataRegisterTest {
    private record Entry(String id, int value) implements SearchableModData {
        @Override
        public String getId() {
            return id;
        }
    }

    @Test
    void streamFollowsIteratorOrder() {
        Entry first = new Entry("first", 1);
        Entry second = new Entry("second", 2);
        DataRegister<Entry> fifo = new DataRegister<>(0, true);
        DataRegister<Entry> lifo = new DataRegister<>(0, false);

        for (DataRegister<Entry> register : List.of(fifo, lifo)) {
            register.register(first);
            register.register(second);
        }

        assertEquals(List.of(first, second), fifo.stream().toList());
        assertEquals(List.of(second, first), lifo.stream().toList());
    }

    @Test
    void replacementKeepsOneEntryAtItsLatestRegistrationPosition() {
        Entry first = new Entry("a", 1);
        Entry second = new Entry("b", 2);
        Entry replacement = new Entry("a", 3);
        SearchableDataRegister<Entry> fifo = new SearchableDataRegister<>(0, true);
        SearchableDataRegister<Entry> lifo = new SearchableDataRegister<>(0, false);

        for (SearchableDataRegister<Entry> register : List.of(fifo, lifo)) {
            register.register(first);
            register.register(second);
            register.register(replacement);
            register.register(replacement);
            assertSame(replacement, register.getValueById("a"));
        }

        assertEquals(List.of(second, replacement), fifo.stream().toList());
        assertEquals(List.of(replacement, second), lifo.stream().toList());
    }

    @Test
    void iteratorsCannotRemoveDataAndKeepTheirSnapshot() {
        Entry entry = new Entry("a", 1);
        SearchableDataRegister<Entry> register = new SearchableDataRegister<>(0, true);
        register.register(entry);
        var iterator = register.iterator();
        var snapshot = register.iterator();

        assertSame(entry, iterator.next());
        assertThrows(UnsupportedOperationException.class, iterator::remove);
        assertSame(entry, register.getValueById("a"));
        assertEquals(List.of(entry), register.stream().toList());

        register.clear();
        assertSame(entry, snapshot.next());
        assertFalse(register.iterator().hasNext());
        assertNull(register.getValueById("a"));
    }

    @Test
    void validationBeforeInsertionLeavesBothCollectionsUnchanged() {
        SearchableDataRegister<Entry> register = new SearchableDataRegister<>(0, true);
        assertThrows(NullPointerException.class, () -> register.register(new Entry(null, 1)));
        assertThrows(IllegalArgumentException.class, () -> register.register(new Entry(" ", 2)));
        assertTrue(register.stream().toList().isEmpty());
    }
}
