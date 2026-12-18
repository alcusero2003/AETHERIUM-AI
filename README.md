# AETHERIUM-AI

Cerebro de inteligencia compartido para el ecosistema AETHERIUM: plugins, mods cliente, mods servidor y paquetes de recursos.

> Versión de trabajo: 0.3.0. Estado: fundación en desarrollo. La rama de trabajo ya incluye un primer agente local determinista de solo lectura, contratos de planificación, registro de herramientas, verificación, autorización y memoria en proceso. No es todavía un modelo generativo ni un agente autónomo completo; consulta `docs/ADVANCED_MODE.md` para conocer los límites.

## Objetivos

- API universal y contratos estables para integrar cualquier proyecto AETHERIUM.
- Arquitectura híbrida: motor local determinista y proveedor generativo externo opcional.
- Funcionamiento degradado y seguro cuando la IA, Internet, CORE o un proveedor externo no estén disponibles.
- Memoria, contexto, estadísticas y auditoría con límites de privacidad y retención.
- Seguridad por capacidades, permisos mínimos, autorización explícita y registro de acciones.
- SDK y adaptadores para Paper, Fabric y herramientas de validación de paquetes de recursos.
- Compatibilidad entre proyectos alojados en distintas cuentas y repositorios GitHub.
- Preparación de futuras extensiones, incluido AETHERIUM-BUILDER como proyecto independiente.

## Principios no negociables

1. Ningún plugin, mod o pack debe necesitar AETHERIUM-AI para arrancar o conservar sus funciones esenciales.
2. La integración con AETHERIUM-CORE y AETHERIUM-AI es opcional y detectable.
3. Los packs de recursos son datos pasivos: no ejecutan código ni reciben capacidades de IA.
4. El motor local funciona sin Internet para reglas, validaciones, diagnósticos y automatizaciones deterministas.
5. Los proveedores externos son opcionales, intercambiables y nunca son la única ruta para funciones esenciales.
6. La IA puede analizar y recomendar; las acciones sensibles requieren permisos y autorización explícita.
7. Los cambios del mundo, inventarios, jugadores, archivos críticos y operaciones destructivas deben tener límites, auditoría y confirmación.
8. Las integraciones se versionan mediante contratos y rangos de compatibilidad, no por asumir que todos los proyectos usan la misma versión.
9. Los repositorios y cuentas GitHub son mixtos: cualquiera puede alojar plugins, mods, clientes, servidores o recursos. La cuenta propietaria no determina el tipo de proyecto.

## Arquitectura prevista

| Módulo | Responsabilidad |
| --- | --- |
| `aetherium-ai-api` | Interfaces, eventos, solicitudes, respuestas y contratos estables |
| `aetherium-ai-engine` | Motor local, reglas, planificación y coordinación |
| `aetherium-ai-provider-spi` | Contrato de proveedores generativos externos |
| `aetherium-ai-memory` | Memoria, contexto, estadísticas y políticas de retención |
| `aetherium-ai-security` | Capacidades, permisos, autorizaciones y auditoría |
| `aetherium-ai-sdk` | Herramientas de integración para proyectos AETHERIUM |
| `aetherium-ai-adapter-paper` | Integración opcional con servidores Paper |
| `aetherium-ai-adapter-fabric` | Integración opcional con mods Fabric |
| `aetherium-ai-resource-pack` | Lectura y validación de manifiestos; nunca ejecuta código del pack |

## Integración con AETHERIUM-CORE

CORE conserva la responsabilidad de descubrir, registrar y coordinar módulos del ecosistema. AETHERIUM-AI aporta inteligencia, API de IA, memoria, motor, seguridad y SDK. Se integran mediante contratos versionados y protocolo documentado; no se duplican responsabilidades.

## Futuro AETHERIUM-BUILDER

El constructor inteligente de Minecraft se desarrollará más adelante en un repositorio independiente. AETHERIUM-AI podrá ofrecerle servicios de análisis visual, planificación y razonamiento mediante su API. El constructor tendrá sus propios adaptadores de WorldEdit/FAWE, vista previa, límites, permisos, confirmación y reversión. No se incluye código de construcción del mundo en este repositorio inicial.

## Desarrollo

- Java 21 como línea base.
- Gradle multi-módulo.
- Adaptadores opcionales y dependencias aisladas.
- CI para compilación, pruebas y validación de manifiestos.
- No publicar versiones estables ni integrar cambios sin revisión.

Consulta `docs/ARCHITECTURE.md`, `docs/ADVANCED_MODE.md`, `docs/SECURITY.md`, `docs/INTEGRATION.md` y `docs/ROADMAP.md`. El diseño del modo avanzado define un agente acotado, razonamiento local primero, proveedores opcionales, herramientas tipadas, memoria aislada, verificación y autorización por acción.

## Estado real

Este repositorio comienza como una fundación de arquitectura y contratos. Una capacidad se considerará implementada únicamente cuando exista código, pruebas y validación de compilación que lo demuestren.
