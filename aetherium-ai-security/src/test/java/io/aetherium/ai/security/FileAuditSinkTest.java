package io.aetherium.ai.security;

import io.aetherium.ai.api.AiCapability;
import io.aetherium.ai.api.PlanRisk;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class FileAuditSinkTest {
    @Test
    void appendsMetadataAcrossSinkInstancesWithoutRawDelimiterInjection() throws Exception {
        Path directory = Files.createTempDirectory("aetherium-audit");
        Path log = directory.resolve("audit.log");
        AuditEvent first = new AuditEvent(Instant.parse("2026-12-14T12:00:00Z"),
                "corr-1", "actor-1", "server:test", "plan-1", "step-1",
                "tool-1", AiCapability.ANALYZE, PlanRisk.READ_ONLY, "STEP_PROPOSED");
        AuditEvent second = new AuditEvent(Instant.parse("2026-12-14T12:00:01Z"),
                "corr-2", "actor\t2", "server:test", "plan-2", "step-2",
                "tool-2", AiCapability.ANALYZE, PlanRisk.READ_ONLY, "COMPLETED");

        new FileAuditSink(log).append(first);
        new FileAuditSink(log).append(second);

        var lines = Files.readAllLines(log);
        assertEquals(2, lines.size());
        assertEquals("STEP_PROPOSED", decode(lines.get(0).split("\\t", -1)[9]));
        assertEquals("COMPLETED", decode(lines.get(1).split("\\t", -1)[9]));
        assertFalse(lines.get(1).contains("actor\t2"));
        assertEquals(10, lines.get(1).split("\\t", -1).length);
    }

    private static String decode(String value) {
        return new String(Base64.getUrlDecoder().decode(value), StandardCharsets.UTF_8);
    }

    @Test
    void createsMissingParentDirectories() throws Exception {
        Path log = Files.createTempDirectory("aetherium-audit")
                .resolve("nested/audit.log");
        new FileAuditSink(log).append(new AuditEvent(Instant.now(), "c", "a", "s",
                "p", "st", "t", AiCapability.ANALYZE, PlanRisk.READ_ONLY, "OK"));
        assertTrue(Files.size(log) > 0);
    }
}
