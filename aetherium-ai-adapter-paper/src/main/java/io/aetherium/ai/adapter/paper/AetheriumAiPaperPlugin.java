package io.aetherium.ai.adapter.paper;

import io.aetherium.ai.api.AiCapability;
import io.aetherium.ai.api.AiService;
import io.aetherium.ai.api.ExecutionBudget;
import io.aetherium.ai.engine.LocalAiService;
import io.aetherium.ai.engine.LocalPlanner;
import io.aetherium.ai.engine.PlanVerifier;
import io.aetherium.ai.engine.ToolRegistry;
import io.aetherium.ai.security.CapabilityAllowListAuthorizationService;
import io.aetherium.ai.security.DenyAllApprovalGate;
import io.aetherium.ai.security.InMemoryAuditSink;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Set;

/**
 * Optional Paper service provider for AETHERIUM-CORE and other trusted plugins.
 * The exposed runtime is local, read-only and denies every mutation request.
 */
public final class AetheriumAiPaperPlugin extends JavaPlugin {
    private AiService aiService;

    @Override
    public void onEnable() {
        aiService = new LocalAiService(
                new LocalPlanner(),
                new ToolRegistry(),
                new CapabilityAllowListAuthorizationService(Set.of(AiCapability.ANALYZE)),
                new PlanVerifier(),
                ExecutionBudget.conservativeDefault(),
                new InMemoryAuditSink(),
                new DenyAllApprovalGate()
        );
        getServer().getServicesManager().register(
                AiService.class, aiService, this, ServicePriority.Normal);
        getLogger().info("AETHERIUM-AI 0.3.0 ready: local read-only service registered.");
    }

    @Override
    public void onDisable() {
        if (aiService != null) {
            getServer().getServicesManager().unregister(AiService.class, aiService);
            aiService = null;
        }
        getLogger().info("AETHERIUM-AI Paper adapter disabled.");
    }
}
