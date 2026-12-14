package io.aetherium.ai.security;

import io.aetherium.ai.api.*;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZoneId;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class OneTimeApprovalGateTest {
    private static final Instant NOW = Instant.parse("2026-12-14T12:00:00Z");

    private AiRequest request() {
        return new AiRequest("corr-1", "change setting", Map.of(), Map.of(),
                Set.of(AiCapability.ANALYZE), "admin-1", "server:survival");
    }

    private AiPlan plan() {
        return new AiPlan("plan-1", "change server setting", java.util.List.of(step()));
    }

    private PlanStep step() {
        return new PlanStep("step-1", "server.set-rule", AiCapability.EXECUTE_ACTION,
                PlanRisk.MUTATION, Map.of("rule", "pvp", "value", "false"), "pvp disabled");
    }

    @Test
    void grantIsBoundToExactActorScopePlanAndStepAndCanBeUsedOnlyOnce() {
        OneTimeApprovalGate gate = new OneTimeApprovalGate(
                Clock.fixed(NOW, ZoneOffset.UTC));
        gate.grantAfterAuthentication(request(), plan(), step(), Duration.ofMinutes(2));

        assertTrue(gate.isApproved(request(), plan(), step()));
        assertFalse(gate.isApproved(request(), plan(), step()));
        assertFalse(gate.isApproved(new AiRequest("corr-1", "change setting", Map.of(),
                Map.of(), Set.of(AiCapability.ANALYZE), "other-admin", "server:survival"),
                plan(), step()));
    }

    @Test
    void rejectsChangedTargetWithoutConsumingExactGrant() {
        OneTimeApprovalGate gate = new OneTimeApprovalGate(
                Clock.fixed(NOW, ZoneOffset.UTC));
        gate.grantAfterAuthentication(request(), plan(), step(), Duration.ofSeconds(30));

        PlanStep changed = new PlanStep("step-1", "server.set-rule", AiCapability.MANAGE_SERVER,
                PlanRisk.MUTATION, Map.of("rule", "pvp", "value", "true"), "pvp enabled");
        assertFalse(gate.isApproved(request(), plan(), changed));
        assertTrue(gate.isApproved(request(), plan(), step())); // mismatch cannot consume the exact grant\n        assertFalse(gate.isApproved(request(), plan(), step())); // grant is one-time
    }

    @Test
    void validatesGrantLifetime() {
        OneTimeApprovalGate gate = new OneTimeApprovalGate(
                Clock.fixed(NOW, ZoneOffset.UTC));
        assertThrows(IllegalArgumentException.class, () ->
                gate.grantAfterAuthentication(request(), plan(), step(), Duration.ZERO));
        assertThrows(IllegalArgumentException.class, () ->
                gate.grantAfterAuthentication(request(), plan(), step(), Duration.ofMinutes(11)));
    }
    @Test
    void rejectsExpiredGrant() {
        MutableClock clock = new MutableClock(NOW);
        OneTimeApprovalGate gate = new OneTimeApprovalGate(clock);
        gate.grantAfterAuthentication(request(), plan(), step(), Duration.ofSeconds(30));
        clock.advance(Duration.ofSeconds(31));
        assertFalse(gate.isApproved(request(), plan(), step()));
    }

    private static final class MutableClock extends Clock {
        private Instant instant;
        private MutableClock(Instant instant) { this.instant = instant; }
        void advance(Duration duration) { instant = instant.plus(duration); }
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return instant; }
    }

}
