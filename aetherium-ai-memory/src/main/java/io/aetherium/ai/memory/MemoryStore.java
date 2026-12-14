package io.aetherium.ai.memory;

import java.util.Optional;

/** Scoped memory abstraction. Implementations must enforce retention and ownership policies. */
public interface MemoryStore {
    void put(String scope, String key, String value);
    Optional<String> get(String scope, String key);
    boolean delete(String scope, String key);
}
