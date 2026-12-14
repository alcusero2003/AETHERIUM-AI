# Integration guide

## General contract

Every project declares a stable ID, semantic version, project type, capabilities, optional dependencies and compatibility ranges in `aetherium-project.yml`. Do not infer project type from its GitHub account or repository name.

## Optional integration rules

- Projects must start and retain essential features when AETHERIUM-AI is absent.
- Projects must start and retain essential features when AETHERIUM-CORE is absent.
- Detect integrations at runtime and negotiate API/protocol versions.
- If an integration is missing or incompatible, disable only that integration and log a clear diagnostic.
- Avoid hard dependencies from shared API modules on Paper, Fabric, Minecraft or external provider SDKs.

## Platform adapters

### Paper
The Paper adapter is server-side. It may expose approved game/server capabilities through narrow interfaces. It must not bypass Bukkit/Paper permissions, protection plugins or server-thread requirements.

### Fabric
The Fabric adapter is optional and client-safe. It must not contain server secrets or assume that a client can authorize server-side actions. Server-authoritative changes require a server plugin/mod and a validated protocol.

### Resource packs
Resource packs are passive. The resource-pack module only parses declared metadata/manifests and validates compatibility; it never loads executable AI behavior from a pack.

## Future Builder integration

AETHERIUM-BUILDER remains a separate repository. It can call the AI API for analysis and planning, then use its own server adapter to execute approved WorldEdit/FAWE operations. AI output is a proposed plan, not an instruction to immediately modify the world.
