# Advanced mode — technical design

**Status:** design baseline for implementation; not a claim that an advanced autonomous model already exists.
**Target:** evolve AETHERIUM-AI without making a commercial provider, Internet access, AETHERIUM-CORE or any platform adapter mandatory.

## 1. Product objective

Advanced mode is a bounded agent runtime that can understand a request, build a plan, select approved capabilities, execute steps, inspect results and explain what happened. It combines deterministic local intelligence with optional generative models.

It is not initially a model trained from scratch. The first deliverable is a reliable orchestration and tool-use system. Model training/fine-tuning is a later research track after datasets, evaluation criteria, hardware and governance exist.

## 2. Runtime architecture

1. **Request gateway** — validates identity, input size, source and request type.
2. **Context assembler** — retrieves only authorized project/server/player context and relevant scoped memories.
3. **Task classifier** — distinguishes questions, diagnostics, plans, read-only tools and actions.
4. **Planner** — produces a typed, bounded plan with goals, prerequisites, risk level and success checks.
5. **Policy and approval gate** — checks capabilities and permissions before every tool invocation; sensitive actions pause for explicit approval.
6. **Execution orchestrator** — runs approved steps with deadlines, cancellation, quotas, retries and a maximum step budget.
7. **Local reasoning engine** — deterministic rules, validators, diagnostics, calculations, compatibility checks and safe fallbacks.
8. **Provider router** — optionally selects a configured provider through the provider SPI; supports unavailable-provider fallback and never assumes one vendor.
9. **Tool registry** — exposes narrow, typed capabilities supplied by trusted adapters; no arbitrary shell, code execution or unrestricted filesystem access.
10. **Memory service** — stores scoped facts, preferences, task outcomes and summaries under retention policies; memory never grants permission.
11. **Verifier** — checks tool results and plan postconditions; failed verification must be reported, not presented as success.
12. **Audit and evaluation** — records privacy-safe events and measures task success, latency, cost, safety and fallback behavior.

## 3. Execution cycle

Request -> authorize -> assemble context -> classify -> plan -> policy check -> approve if required -> execute bounded step -> verify -> update scoped memory -> respond.

The cycle must have hard limits: maximum steps, wall-clock time, token/input size, tool calls and resource usage. A plan is data, not executable code. Tool arguments are schema-validated. Provider output is untrusted until validated.

## 4. Local-first and provider strategy

- Local mode is always available for deterministic tasks and must work offline.
- External providers are optional adapters behind aetherium-ai-provider-spi.
- Claude/Anthropic may be one optional adapter, alongside local inference and other providers; no provider SDK belongs in the platform-neutral API.
- Provider credentials remain server-side in environment/secret storage. Never package secrets in Fabric clients, plugins distributed to players or resource packs.
- Routing policy considers task capability, privacy classification, configured provider, budget and availability.
- Timeouts, rate limits, invalid output or provider outage trigger a controlled local fallback or a clear unsupported result. Never silently claim the fallback completed a generative task it cannot perform.

## 5. Memory model

Use explicit scopes such as installation, server, project and user. Each record should carry owner/scope, purpose, creation/update time, provenance, confidence where applicable, retention and deletion metadata. Retrieval is permission-filtered. Secrets and sensitive player data are excluded by default. Memory may inform a plan but cannot authorize an operation.

## 6. Tool and permission model

Capabilities are registered by trusted Paper/Fabric/CORE adapters and described with stable IDs, version, input/output schemas and risk tier.

- Tier 0: pure computation and local validation.
- Tier 1: read-only access to explicitly exposed information.
- Tier 2: draft or preview; no world/server mutation.
- Tier 3: reversible or bounded mutation; explicit permission and per-action approval.
- Tier 4: destructive/high-impact action; disabled by default and requires stronger confirmation plus recovery strategy.

Authorization is checked server-side at execution time. Client requests are never trusted as proof of permission. No generated shell commands, scripts, arbitrary Java, or direct database writes.

## 7. Multimodal interfaces

Define platform-neutral interfaces for text, image and structured-file inputs, but keep actual image/model processing in optional provider or local-model adapters. Preserve provenance and mark inferred facts/geometry as estimates. The future AETHERIUM-BUILDER may consume image-analysis and planning APIs, but remains a separate repository and owns WorldEdit/FAWE execution, previews, region checks and rollback.

## 8. Evaluation and release gates

Every milestone needs automated tests and a small versioned evaluation set. Track:
- task completion and verifier pass rate;
- unsafe-action rejection and approval enforcement;
- provider outage/fallback correctness;
- memory isolation and deletion behavior;
- latency, resource usage and provider cost;
- compatibility across Java 21, Paper/Fabric adapter boundaries and supported API versions.

Do not describe the system as self-learning or autonomous until those capabilities have explicit implementations, measurable evaluations and documented controls.

## 9. Delivery sequence

### A — Contracts
Define typed plan/step/result, capability descriptors, execution context, cancellation, budgets, provider request/response and audit events.

### B — Local agent runtime
Implement classifier hooks, deterministic planner baseline, bounded orchestrator, verifier and offline tests. Begin with read-only tools.

### C — Security and memory
Implement scoped storage, retention/deletion, policy engine, approvals and audit tests before enabling mutation tools.

### D — Provider routing
Complete provider SPI, timeout/retry/fallback rules and a mock provider. Add Claude only as an optional adapter after the contract is stable.

### E — Multimodal and platform adapters
Add image/file capability contracts, then Paper/Fabric adapters with least-privilege tools and server-authoritative checks.

### F — Optimization research
Only after evaluation data exists, investigate local model serving, retrieval improvements, fine-tuning or specialized models. Do not train on private server/player data without explicit governance and consent.

## 10. Definition of done for the first advanced-mode milestone

- Offline deterministic request can be planned, executed and verified.
- A read-only tool can be invoked through a typed capability.
- Step/time/resource budgets and cancellation are enforced.
- Unauthorized actions are rejected; sensitive actions require approval.
- A mock provider can be enabled/disabled without changing core API.
- Provider failure leaves local functionality operational.
- Memory scopes cannot read each other's records.
- CI runs unit, security and compatibility tests.
- Documentation clearly distinguishes implemented features from planned capabilities.
