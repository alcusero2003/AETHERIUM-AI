# Security, permissions, audit and memory

## Default-deny capabilities

The engine and providers receive no implicit access to game state, player data, files or administrative operations. Integrations expose narrow capabilities and check authorization at the point of use.

## Risk tiers

1. **Read-only analysis:** diagnostics, aggregate statistics and recommendations, limited to explicitly exposed data.
2. **Low-impact assistance:** drafts, plans and non-destructive suggestions; user can review before applying.
3. **Sensitive operations:** modifying worlds, blocks, inventories, player state, permissions, configuration or critical files. Require an explicit permission grant and an approval step.
4. **Destructive or irreversible operations:** disabled by default; require stronger confirmation, bounded scope and an available recovery plan.

## Audit and approval status

The engine now emits metadata-only audit events for proposed steps, authorization decisions and outcomes. The initial in-memory sink is bounded to 2,000 events and is only a development prototype: events disappear when the process stops. Production adapters must use durable, access-controlled storage, retention limits and tamper-evident handling. Audit records must never contain prompts, secrets, credentials or raw player payloads.

The approval contract is bound to the request actor, resource scope, plan and step. A platform implementation must verify the authenticated actor, exact target, expiry and one-time use. The default approval gate denies everything. **Even a positive approval does not enable mutations in this release**; the engine rejects every non-read-only step. A separate reviewed release and platform integration are required before any mutation can execute.

Audit storage failure stops execution before a tool is invoked. A failure while recording a completed read-only step is reported as an error; it cannot undo that read-only operation.

## Required controls

- Least privilege and capability-scoped tokens.
- Server-side authorization; never trust a client-only permission decision.
- Explicit confirmation for sensitive changes.
- Audit records containing actor, capability, target, time, outcome and correlation ID, without logging secrets.
- Timeouts, quotas, bounded workloads and cancellation.
- Validate provider output as untrusted data.
- Never execute arbitrary generated code, shell commands or scripts from model output.
- Protect credentials; never embed provider keys in Fabric clients or resource packs.
- Fail closed when authorization or audit cannot be established.

## Memory and privacy

Memory is scoped by purpose and owner (for example, server, project or player) and must have configurable retention and deletion policies. Store only information needed for the declared feature. Do not treat model context as a permission grant. Provide inspection/export/deletion mechanisms to administrators where applicable. Avoid collecting secrets or sensitive player information by default.

## World-building safeguards for future Builder integration

The Builder must independently verify WorldEdit/FAWE permissions and region protections, enforce maximum volume/block budgets, show a preview and material estimate, require confirmation, avoid overwriting protected/existing builds unless explicitly approved, support cancellation and provide rollback where technically possible.
