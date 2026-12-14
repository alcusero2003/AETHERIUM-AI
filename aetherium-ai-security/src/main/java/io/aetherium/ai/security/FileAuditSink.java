package io.aetherium.ai.security;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermission;
import java.time.Instant;
import java.util.Base64;
import java.util.Set;

/**
 * Durable, append-only JSON-free audit log for a single trusted server process.
 * Each field is URL-safe Base64 encoded to prevent delimiter and newline injection.
 * Protect the parent directory with operating-system permissions and back it up securely.
 */
public final class FileAuditSink implements AuditSink {
    private static final Object JVM_FILE_LOCK = new Object();
    private final Path file;

    public FileAuditSink(Path file) {
        this.file = file.toAbsolutePath().normalize();
        try {
            Path parent = this.file.getParent();
            if (parent != null) Files.createDirectories(parent);
            if (!Files.exists(this.file)) Files.createFile(this.file);
            restrictPermissions(this.file);
        } catch (IOException failure) {
            throw new UncheckedIOException("Unable to initialize audit log", failure);
        }
    }

    @Override
    public synchronized void append(AuditEvent event) {
        if (event == null) throw new IllegalArgumentException("event is required");
        String line = String.join("\t",
                event.occurredAt().toString(),
                encode(event.correlationId()),
                encode(event.actorId()),
                encode(event.resourceScope()),
                encode(event.planId()),
                encode(event.stepId()),
                encode(event.toolId()),
                event.capability().name(),
                event.risk().name(),
                encode(event.outcome())) + "\n";
        byte[] bytes = line.getBytes(StandardCharsets.UTF_8);
        synchronized (JVM_FILE_LOCK) {
            try (FileChannel channel = FileChannel.open(file,
                    StandardOpenOption.WRITE, StandardOpenOption.APPEND);
                 var lock = channel.lock()) {
                ByteBuffer buffer = ByteBuffer.wrap(bytes);
                while (buffer.hasRemaining()) channel.write(buffer);
                channel.force(true);
            } catch (IOException failure) {
                throw new UncheckedIOException("Unable to append audit event", failure);
            }
        }
    }

    private static String encode(String value) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static void restrictPermissions(Path path) throws IOException {
        try {
            Files.setPosixFilePermissions(path, Set.of(
                    PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE));
        } catch (UnsupportedOperationException ignored) {
            // Non-POSIX platforms must protect the audit directory through OS/ACL policy.
        }
    }
}
