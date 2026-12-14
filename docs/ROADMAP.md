# Roadmap

This roadmap records intended work; a milestone is complete only after implementation, tests and build verification.

## Phase 0 — Foundation
- [x] Initialize repository and define ecosystem boundaries.
- [x] Define hybrid architecture, optional integrations and security principles.
- [ ] Implement module contracts and project manifest validation.
- [ ] Add CI and build verification.
- [ ] Establish compatibility/versioning policy with AETHERIUM-CORE.

## Advanced mode — staged implementation
- [x] Document the advanced-mode architecture, provider independence, bounded agent cycle and security gates (`docs/ADVANCED_MODE.md`).
- [ ] Implement typed plans, steps, results, capability descriptors and execution budgets.
- [ ] Build the offline local agent runtime and verifier; start with read-only tools.
- [ ] Complete scoped memory, authorization, approvals and audit tests.
- [ ] Add provider routing with mock provider, timeout/fallback tests and optional Claude adapter.
- [ ] Add multimodal contracts and platform adapters after the core runtime is validated.

## Phase 1 — API and local engine
- [ ] Define request/response, context, capability and result contracts.
- [ ] Implement deterministic local rule engine and diagnostics.
- [ ] Add cancellation, timeouts and bounded execution.
- [ ] Add API compatibility tests.

## Phase 2 — Security and memory
- [ ] Implement scoped memory interfaces and retention policies.
- [ ] Implement permission/capability checks and approval workflow.
- [ ] Implement audit events and privacy-safe logging.
- [ ] Add security tests.

## Phase 3 — Provider and SDK
- [ ] Implement provider SPI and at least one optional provider adapter.
- [ ] Add fallback behavior for unavailable providers.
- [ ] Publish SDK integration examples.
- [ ] Verify that credentials remain server-side.

## Phase 4 — Ecosystem adapters
- [ ] Paper adapter.
- [ ] Fabric adapter and server-authoritative messaging contracts.
- [ ] Passive resource-pack manifest validation.
- [ ] Compatibility tests with CORE and representative projects.

## Phase 5 — Future Builder ecosystem project
- [ ] Create AETHERIUM-BUILDER as a separate repository.
- [ ] Connect Builder to AI image-analysis and planning APIs.
- [ ] Add independent WorldEdit/FAWE adapter, preview, material estimates, bounds, permissions, confirmation and rollback.
- [ ] Test on a staging server before any production use.

## Release policy
Use semantic versioning. Breaking API changes require a major version or an explicitly versioned contract. Do not label a milestone stable until CI, tests and integration checks pass.
