# AETHERIUM-AI architecture

## Purpose and boundaries

AETHERIUM-AI is the shared intelligence layer for the whole AETHERIUM ecosystem: Paper plugins, Fabric client mods, server-side mods, tools and resource packs. It is not the owner of project discovery or ecosystem lifecycle; those responsibilities remain with AETHERIUM-CORE.

AETHERIUM-AI must be useful without CORE and must never become a mandatory runtime dependency for another project.

## Hybrid intelligence model

### Local engine (default foundation)
- Deterministic rules, validation, diagnostics, statistics and bounded automation.
- Runs without Internet access.
- Exposes explicit capabilities; it does not gain arbitrary access to the server, client or filesystem.
- Keeps essential gameplay and administration behavior operational if external services fail.

### External generative provider (optional)
- Pluggable provider interface; no single vendor is hard-coded into the public API.
- Disabled or unconfigured by default.
- Network failures, timeouts, rate limits or provider removal must fall back to local behavior.
- Secrets are supplied through server-side configuration/secret stores and never shipped in client mods or resource packs.
- Provider output is untrusted input and must pass validation and authorization before actions.

## Modules

- `aetherium-ai-api`: stable, platform-neutral contracts and data types.
- `aetherium-ai-engine`: local orchestration, rules and deterministic planning.
- `aetherium-ai-provider-spi`: provider extension point; provider implementations remain optional.
- `aetherium-ai-memory`: scoped context, preferences, statistics and retention policies.
- `aetherium-ai-security`: permission checks, capability grants, approvals and audit events.
- `aetherium-ai-sdk`: integration helpers and compatibility utilities.
- `aetherium-ai-adapter-paper`: optional server adapter.
- `aetherium-ai-adapter-fabric`: optional client/mod adapter.
- `aetherium-ai-resource-pack`: passive manifest and metadata validation only.

## Relationship with CORE

CORE registers and coordinates ecosystem modules, publishes shared discovery/protocol contracts and reports module availability. AI provides intelligence services and AI-specific policy. Avoid duplicating CORE's module registry. Integrations use versioned interfaces and capability negotiation.

## Cross-account repository model

GitHub accounts are mixed hosting locations, not product categories. A repository can contain any AETHERIUM project type. Every project identifies itself with a stable project ID, owner/repository metadata, version, capabilities and optional integrations. Cross-repository integration must use published artifacts/contracts and explicit compatibility ranges, never assumptions about account ownership.

## Resource packs

Resource packs are passive data. AI may read and validate a declared manifest or metadata supplied by trusted tooling. Packs do not run AI code, scripts, providers, network requests or privileged actions.

## Future AETHERIUM-BUILDER

AETHERIUM-BUILDER will be a separate project. It may consume AI APIs for image understanding, structural inference, block palette suggestions and build planning. WorldEdit/FAWE execution, selection handling, previews, region checks, block placement and rollback belong to the Builder's own adapters and must be guarded by permissions and explicit user confirmation. A single screenshot cannot reveal hidden sides/interiors; inferred geometry must be marked as estimated and allow multi-view references.

## Failure behavior

- CORE absent: AI-capable projects continue without central discovery, using local configuration.
- AI absent: all dependent projects retain their non-AI functionality.
- Internet/provider absent: local engine continues.
- Optional platform adapter absent: platform-neutral modules still build and run.
- Invalid or incompatible manifest: integration is rejected safely and reported clearly.
