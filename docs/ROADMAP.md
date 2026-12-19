# Roadmap

This roadmap records intended work; a milestone is complete only after implementation, tests and build verification.

## Phase 0 — Foundation
- [x] Initialize repository and define ecosystem boundaries.
- [x] Define hybrid architecture, optional integrations and security principles.
- [ ] Complete compatibility/versioning policy with AETHERIUM-CORE.

## Advanced mode — staged implementation
- [x] Document advanced-mode architecture, provider independence and security gates.
- [x] Add typed request identity/scope, plan, step, risk, result and execution-budget contracts.
- [x] Implement the first offline deterministic planner and bounded read-only executor.
- [x] Add a trusted tool registry and postcondition verifier.
- [x] Add deny-by-default and explicit capability allow-list authorization implementations.
- [x] Add process-local scoped memory prototype with isolation/deletion tests.
- [x] Add initial engine and memory unit tests; initial CI runs passed.
- [x] Add optional provider routing gated by explicit GENERATE_TEXT capability, with timeout and local fallback rules.
- [x] Validate provider routing and fallback tests on the 0.2.0 CI run.
- [x] Add metadata-only audit events and bounded in-memory audit prototype.
- [x] Add approval-gate contract bound to actor/scope/plan/step with deny-all default.
- [x] Keep all mutation execution disabled even when an approval adapter reports approval.
- [ ] Replace process-local audit with durable, access-controlled storage and retention policies.
- [ ] Add authenticated platform approval adapter with expiry and one-time token consumption.
- [ ] Add enforceable per-tool cancellation and execution timeouts.
- [ ] Add an optional Claude adapter after provider contracts are stable.
- [ ] Add multimodal contracts and platform adapters after core runtime validation.

## Phase 1 — API and local engine
- [x] Define initial request/response, capability, plan and result contracts.
- [x] Implement deterministic read-only local execution baseline.
- [x] Bound request context keys, values and aggregate size; expose immutable registered-tool diagnostics.
- [x] Add request-boundary regression tests; continue formal API compatibility matrix in a later milestone.

## Phase 2 — Security and memory
- [x] Add basic scoped memory abstraction and development implementation.
- [x] Add authorization interface and deny-by-default behavior.
- [ ] Add durable storage, authenticated scope ownership, retention and deletion policies.
- [ ] Implement approvals, audit trail and security test suite.

## Phase 3 — Provider and SDK
- [x] Implement provider SPI routing with explicit opt-in and bounded response validation.
- [x] Add timeout, failure fallback and refusal-preservation behavior.
- [ ] Add optional Claude adapter after provider contracts are stable.
- [ ] Verify that credentials remain server-side.

## Phase 4 — Ecosystem adapters
- [ ] Paper adapter with server-authoritative permission checks.
- [ ] Fabric adapter and validated protocol contracts.
- [ ] Passive resource-pack manifest validation.
- [ ] Compatibility tests with CORE and representative projects.

## Phase 5 — Future Builder ecosystem project
- [ ] Create AETHERIUM-BUILDER as a separate repository.
- [ ] Connect Builder to AI image-analysis and planning APIs.
- [ ] Add independent WorldEdit/FAWE adapter, preview, material estimates, bounds, permissions, confirmation and rollback.
- [ ] Test on a staging server before any production use.

## Release policy
Use semantic versioning. Breaking API changes require a major version or an explicitly versioned contract. Do not label a milestone stable until CI, tests and integration checks pass.
