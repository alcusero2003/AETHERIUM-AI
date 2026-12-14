# Security, permissions and memory

## Default-deny capabilities

The engine and providers receive no implicit access to game state, player data, files or administrative operations. Integrations expose narrow capabilities and check authorization at the point of use.

## Risk tiers

1. **Read-only analysis:** diagnostics, aggregate statistics and recommendations, limited to explicitly exposed data.
2. **Low-impact assistance:** drafts, plans and non-destructive suggestions; user can review before applying.
3. **Sensitive operations:** modifying worlds, blocks, inventories, player state, permissions, configuration or critical files. Require an explicit permission grant and an approval step.
4. **Destructive or irreversible operations:** disabled by default; require stronger confirmation, bounded scope and an available recovery plan.

## Required controls

- Least privilege and capability-scoped tokens.
- Server-side authorization; never trust a client-only permission decision.
- Explicit confirmation for sensitive changes.
- Audit records containing actor, capability, target, time, outcome and correlation ID, without logging secrets.
- Timeouts, quotas, bounded workloads and cancellation.
- Validate provider output as untrusted data.
- Never execute arbitrary generated code, shell commands or scripts from model output.
- Protect credentials; never embed provider keys in Fabric clients or resource packs.
- Fail closed when authorization cannot be established.

## Memory and privacy

Memory is scoped by purpose and owner (for example, server, project or player) and must have configurable retention and deletion policies. Store only information needed for the declared feature. Do not treat model context as a permission grant. Provide inspection/export/deletion mechanisms to administrators where applicable. Avoid collecting secrets or sensitive player information by default.

## World-building safeguards for future Builder integration

The Builder must independently verify WorldEdit/FAWE permissions and region protections, enforce maximum volume/block budgets, show a preview and material estimate, require confirmation, avoid overwriting protected/existing builds unless explicitly approved, support cancellation and provide rollback where technically possible.
