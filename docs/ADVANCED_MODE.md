# Advanced mode — technical design

**Status:** architecture plus first local read-only runtime implemented on the development branch. This is not a trained foundation model or a fully autonomous agent.
**Target:** evolve AETHERIUM-AI without making a commercial provider, Internet access, AETHERIUM-CORE or any platform adapter mandatory.

## 1. Product objective

Advanced mode is a bounded agent runtime that can accept a request, produce a typed plan, select approved capabilities, execute registered tools, inspect results and explain what happened. It combines deterministic local intelligence with optional generative models.

The first deliverable is reliable orchestration and tool use, not training a large model from scratch. Model training/fine-tuning is a later research track after datasets, evaluation criteria, hardware and governance exist.

## 2. Implemented baseline

The current development branch contains:
- Extended immutable request context with actor and resource scope, retaining the previous constructor for compatibility.
- Typed plan, step, risk, tool result and execution budget contracts in the platform-neutral API.
- A deterministic local planner that emits a single read-only analysis step.
- A trusted bootstrap tool registry and a local context-summary tool.
- A bounded local executor with per-step authorization, step/deadline checks and result verification.
- Deny-by-default and explicit capability allow-list authorization implementations.
- A process-local scoped memory prototype with scope-isolation and deletion tests.
- Initial JUnit tests for successful authorized execution, denied execution, missing capabilities and memory scope isolation.

Limitations: the local summary tool currently reports the request it received; it is not a language model and does not deeply reason about arbitrary Minecraft state. The memory prototype is not durable, encrypted or suitable as production persistence. Deadline checks occur between tool calls; blocking tool implementations still need enforceable cancellation/timeouts before third-party tools are enabled. No mutating tools are registered.

## 3. Target runtime architecture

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

## 4. Execution cycle

Request -> authorize -> assemble context -> classify -> plan -> policy check -> approve if required -> execute bounded step -> verify -> update scoped memory -> respond.

The cycle must have hard limits: maximum steps, wall-clock time, input size, tool calls and resource usage. A plan is data, not executable code. Tool arguments are schema-validated. Provider output is untrusted until validated.

## 5. Local-first and provider strategy

- Local mode is always available for deterministic tasks and must work offline.
- External providers are optional adapters behind `aetherium-ai-provider-spi`.
- Claude/Anthropic may be one optional adapter, alongside local inference and other providers; no provider SDK belongs in the platform-neutral API.
- Provider credentials remain server-side in environment/secret storage. Never package secrets in Fabric clients, plugins distributed to players or resource packs.
- Routing policy considers task capability, privacy classification, configured provider, budget and availability.
- Timeouts, rate limits, invalid output or provider outage trigger a controlled local fallback or a clear unsupported result. Never silently claim the fallback completed a generative task it cannot perform.

## 6. Memory model

Use explicit scopes such as installation, server, project and user. Each record should carry owner/scope, purpose, creation/update time, provenance, confidence where applicable, retention and deletion metadata. Retrieval is permission-filtered. Secrets and sensitive player data are excluded by default. Memory may inform a plan but cannot authorize an operation.

## 7. Tool and permission model

Capabilities are registered by trusted Paper/Fabric/CORE adapters and described with stable IDs, version, input/output schemas and risk tier.

- Tier 0: pure computation and local validation.
- Tier 1: read-only access to explicitly exposed information.
- Tier 2: draft or preview; no world/server mutation.
- Tier 3: reversible or bounded mutation; explicit permission and per-action approval.
- Tier 4: destructive/high-impact action; disabled by default and requires stronger confirmation plus recovery strategy.

Authorization is checked server-side at execution time. Client requests are never trusted as proof of permission. No generated shell commands, scripts, arbitrary Java, or direct database writes.

## 8. Evaluation and release gates

Every milestone needs automated tests and a small versioned evaluation set. Track task completion and verifier pass rate, unsafe-action rejection, approval enforcement, provider fallback correctness, memory isolation/deletion, latency, resource usage, provider cost and adapter compatibility.

Do not describe the system as self-learning or autonomous until those capabilities have explicit implementations, measurable evaluations and documented controls.

## 9. Delivery sequence

### A — Contracts
Initial request, plan, step, risk, result and execution-budget contracts are implemented. Continue with capability descriptors, cancellation, provider request/response and audit events.

### B — Local agent runtime
Initial deterministic read-only planner, registered tool execution and result verifier are implemented. Next: richer task classification, diagnostics, enforceable tool timeouts and cancellation.

### C — Security and memory
Basic authorization and in-memory scoped storage are implemented. Next: authenticated ownership, durable storage, retention/deletion, audit and explicit approval workflow before any mutation capability.

### D — Provider routing
A first provider router now exists in the development branch. It calls a provider only when GENERATE_TEXT is explicitly requested, applies a response-size check and timeout, preserves provider refusals, and falls back to local analysis only when ANALYZE is also explicitly authorized. Mock-provider tests are added; latest CI validation is pending. A concrete Claude adapter remains optional future work.

### E — Multimodal and platform adapters
Add image/file capability contracts, then Paper/Fabric adapters with least-privilege tools and server-authoritative checks.

### F — Optimization research
Only after evaluation data exists, investigate local model serving, retrieval improvements, fine-tuning or specialized models. Do not train on private server/player data without explicit governance and consent.

## 10. Definition of done for first advanced-mode milestone

- Offline deterministic request can be planned, executed and verified.
- A read-only tool can be invoked through a typed capability.
- Step/time/resource budgets and cancellation are enforced, including blocking tool cancellation.
- Unauthorized actions are rejected; sensitive actions require approval.
- A mock provider can be enabled/disabled without changing core API.
- Provider failure leaves local functionality operational without overstating local fallback abilities.
- Memory scopes cannot read each other's records and have defined retention/deletion.
- CI runs unit, security and compatibility tests.
- Documentation clearly distinguishes implemented features from planned capabilities.
