package io.aetherium.ai.memory;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InMemoryScopedMemoryStoreTest {
    @Test
    void keepsValuesIsolatedByScopeAndSupportsDeletion() {
        InMemoryScopedMemoryStore store = new InMemoryScopedMemoryStore();
        store.put("server:one", "motd", "Welcome");
        store.put("server:two", "motd", "Hello");

        assertEquals("Welcome", store.get("server:one", "motd").orElseThrow());
        assertEquals("Hello", store.get("server:two", "motd").orElseThrow());
        assertTrue(store.delete("server:one", "motd"));
        assertTrue(store.get("server:one", "motd").isEmpty());
        assertEquals("Hello", store.get("server:two", "motd").orElseThrow());
    }

    @Test
    void rejectsBlankScopeAndKey() {
        InMemoryScopedMemoryStore store = new InMemoryScopedMemoryStore();
        assertThrows(IllegalArgumentException.class, () -> store.put(" ", "key", "value"));
        assertThrows(IllegalArgumentException.class, () -> store.get("scope", " "));
    }
}
