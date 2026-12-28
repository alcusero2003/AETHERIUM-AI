# AETHERIUM-AI

Cerebro de inteligencia compartido para el ecosistema AETHERIUM: plugins, mods cliente, mods servidor y paquetes de recursos.

> Versión de trabajo: 0.3.1. Objetivo de servidor: Paper 26.4.1 / Java 25. Estado: fundación en desarrollo. Incluye un agente local determinista de solo lectura, contratos de planificación, registro de herramientas, verificación, autorización y memoria en proceso. No es todavía un modelo generativo ni un agente autónomo completo; consulta `docs/ADVANCED_MODE.md` para conocer los límites.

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
8. Las integraciones se versionan mediante contratos y rangos de compatibilidad, no por asumir que todos usan la misma versión.
9. Los repositorios y cuentas GitHub son mixtos: cualquiera puede alojar plugins, mods, clientes, servidores o recursos. La cuenta propietaria no determina el tipo de proyecto.

## Arquitectura
| Módulo | Responsabilidad |
| --- | --- |
| `aetherium-ai-api` | Interfaces, eventos, solicitudes, respuestas y contratos estables |
| `aetherium-ai-engine` | Motor local, reglas, planificación y coordinación |
| `aetherium-ai-provider-spi` | Contrato de proveedores generativos externos |
| `aetherium-ai-memory` | Memoria, contexto, estadísticas y políticas de retención |
| `aetherium-ai-security` | Capacidades, permisos, autorizaciones y auditoría |
| `aetherium-ai-sdk` | Herramientas de integración para proyectos AETHERIUM |
| `aetherium-ai-adapter-paper` | Plugin Paper que publica AiService en Bukkit ServicesManager |
| `aetherium-ai-adapter-fabric` | Integración opcional con mods Fabric |
| `aetherium-ai-resource-pack` | Lectura y validación de manifiestos; nunca ejecuta código del pack |

## Compatibilidad Paper 26.4.1
- Compilación con JDK 25 y Gradle 9.9.4.
- API de compilación: `io.papermc.paper:paper-api:26.4.1.build.+`.
- `plugin.yml` declara `api-version: '26.4.1'`.
- El JAR instalable es `aetherium-ai-adapter-paper-0.3.1.jar`; incorpora las dependencias runtime del motor local, API y seguridad. No instalar los JAR de módulos internos por separado.
- Esta compatibilidad de compilación debe completarse con una prueba de arranque en un servidor Paper 26.4.1 real.

## Integración real con AETHERIUM-CORE 0.3.0
El adaptador Paper registra `io.aetherium.ai.api.AiService` como servicio de Bukkit. CORE detecta el proveedor opcionalmente mediante el classloader del plugin, sin enlazar ni duplicar clases de AI. CORE ofrece `/aetherium status` y `/aetherium ai analyze <consulta>`; la consulta solo expone nombre/versión del servidor y jugadores conectados. La ausencia o incompatibilidad de AI no impide iniciar CORE.

El proveedor Paper usa el motor local determinista, permite únicamente `ANALYZE`, aplica límites conservadores y mantiene las mutaciones deshabilitadas. La auditoría de esta fase es en memoria y no sustituye todavía un almacenamiento duradero de producción. El servicio no modifica mundo, inventarios, economía, permisos ni archivos.

## Futuro AETHERIUM-BUILDER
El constructor inteligente de Minecraft se desarrollará más adelante en un repositorio independiente. AETHERIUM-AI podrá ofrecerle servicios de análisis visual, planificación y razonamiento mediante su API. El constructor tendrá sus propios adaptadores de WorldEdit/FAWE, vista previa, límites, permisos, confirmación y reversión. No se incluye código de construcción del mundo en este repositorio inicial.

## Desarrollo
- Java 25 para los módulos compilados en esta línea.
- Gradle multi-módulo.
- Adaptadores opcionales y dependencias aisladas.
- CI para compilación, pruebas y validación de manifiestos.
- No publicar versiones estables ni integrar cambios sin revisión.

Consulta `docs/ARCHITECTURE.md`, `docs/ADVANCED_MODE.md`, `docs/SECURITY.md`, `docs/INTEGRATION.md` y `docs/ROADMAP.md`.

## Estado real
El motor local y el adaptador Paper ya tienen una ruta de servicio ejecutable y de solo lectura. El adaptador Fabric, el SDK público completo, los proveedores generativos externos, la persistencia duradera de auditoría y la prueba en un servidor Minecraft real siguen pendientes. Una capacidad se considera implementada únicamente cuando existe código, pruebas y validación de compilación que lo demuestren.
