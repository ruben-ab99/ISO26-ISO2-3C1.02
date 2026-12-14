# 🏥 Sistema Integral de Gestión de Radiodiagnóstico e Imagen Médica

⚕️ **Servicio de Salud de Castilla-La Mancha (SESCAM)**  
🎓 **Proyecto de curso — Ingeniería del Software II (Curso 2026/27)**  
Grado en Ingeniería en Informática · **Versión final `v1.0.0`**

---

## 🚀 Descripción del Proyecto
Sistema integral para la gestión de pruebas radiológicas, citación, agendas médicas, prescripciones de seguimiento, analítica e imagen médica (DICOM) en el ámbito hospitalario del **SESCAM**.

El proyecto está construido sobre una **arquitectura cliente-servidor multimódulo** desacoplada por contratos/interfaces (patrón MVC), desarrollada siguiendo el **Proceso Unificado de Desarrollo (PUD)** (9 iteraciones: `It0` a `It7` + `ItN`) y apoyada por agentes de Inteligencia Artificial bajo estricta auditoría humana (*"La IA propone, el humano diseña y audita"*).

### Alcance implementado
* **24 Casos de Uso funcionales (`CU-01` a `CU-24`):** cobertura completa para los perfiles de *Paciente*, *Médico*, *Personal de Admisión* y *Administrador del Sistema*, además de servicios transversales (SSO, visor DICOM y catálogo de pruebas).
* **5 Casos de Uso de calidad (`CU-25` a `CU-29`):** seguridad, fiabilidad, compatibilidad (simuladores HCE/RIS/PACS), portabilidad multiplataforma y mantenibilidad según **ISO/IEC 25010**.

---

## 🛠️ Stack Tecnológico
* **Lenguaje y UI:** Java 21 LTS · JavaFX 21 (interfaz gráfica de escritorio en `cliente`)
* **Construcción y Módulos:** Maven 3 (arquitectura multimódulo con 10 submódulos)
* **Calidad y Pruebas:** JUnit 5 · Maven Surefire · JaCoCo (cobertura de código)
* **Control de Versiones y CI/CD:** Git Flow · Semantic Versioning (`v1.0.0`) · GitHub Actions
* **Modelado:** Visual Paradigm (SysML / UML)
* **Asistencia IA:** GitHub Copilot, Claude y Gemini (supervisados mediante revisión por pares en PR)

---

## 📦 Estructura del Proyecto
El repositorio se organiza en un POM padre (`radiodiagnostico`) y los siguientes módulos:
* `contratos` — Interfaces y DTOs compartidos entre cliente y servidor.
* `seguridad-integracion` (`It1`) — Autenticación SSO, roles/permisos e integración hospitalaria (`CU-18`, `CU-20`, `CU-22`).
* `informes-imagenes` (`It2`) — Informes radiológicos, visor DICOM y registro de realización (`CU-09`, `CU-10`, `CU-23`).
* `catalogo-admin` (`It3`) — Gestión de pacientes, catálogo de pruebas y configuración (`CU-12`, `CU-17`, `CU-24`).
* `citacion` (`It4`) — Citas, agendas médicas, listas de espera y notificaciones (`CU-02`, `CU-13`, `CU-14`, `CU-15`).
* `prescripciones` (`It5`) — Solicitudes diagnósticas y prescripciones de seguimiento (`CU-05`, `CU-06`, `CU-07`, `CU-08`).
* `portal-paciente` (`It6`) — Autogestión de citas, historial e incidencias/encuestas (`CU-01`, `CU-03`, `CU-04`).
* `analitica-auditoria` (`It7`) — Estadísticas, informes operativos y auditoría clínica (`CU-11`, `CU-16`, `CU-19`, `CU-21`).
* `servidor` y `cliente` (`ItN`) — Ensamblado del backend, controladores por perfil e interfaz de escritorio JavaFX.

---

## ⚙️ Compilación y Ejecución

### 1. Compilar y ejecutar toda la suite de pruebas
Desde la raíz del repositorio:
```bash
mvn clean verify
```
*(Ejecuta las 36 clases de prueba con JUnit 5, verifica el umbral de cobertura con JaCoCo y valida el desacoplamiento entre módulos).*

### 2. Arrancar la interfaz gráfica de escritorio (JavaFX)
Para lanzar la aplicación cliente con los perfiles de Paciente, Médico, Admisión y Administrador:
```bash
mvn -pl cliente javafx:run
```

### 3. Generar informes HTML de pruebas y cobertura
```bash
mvn site
```

---

## 📚 Documentación, Seguimiento y Trazabilidad

🔗 **[Acceder a la Wiki completa del Proyecto](https://github.com/ruben-ab99/ISO26-ISO2-3C1.02/wiki)**

### Documentación Técnica y Gestión (Wiki)
* 📝 [Requisitos y Casos de Uso (Funcionales y Calidad ISO 25010)](https://github.com/ruben-ab99/ISO26-ISO2-3C1.02/wiki/Requisitos-y-casos-de-uso)
* 🗓️ [Planificación PUD (Iteraciones, releases y plan de recuperación)](https://github.com/ruben-ab99/ISO26-ISO2-3C1.02/wiki/PUD)
* 🏗️ [Decisiones de Arquitectura y Modelo MVC (`DECISIONS.md`)](https://github.com/ruben-ab99/ISO26-ISO2-3C1.02/wiki/Decisiones)
* ⚙️ [Planes de Gestión de Configuración y Calidad](https://github.com/ruben-ab99/ISO26-ISO2-3C1.02/wiki/Planes-de-Gestión)
* 🧪 [Informes de Pruebas (Diseño de casos, Surefire y JaCoCo)](https://github.com/ruben-ab99/ISO26-ISO2-3C1.02/wiki/Informes-de-pruebas)
* 📋 [Actas de Reuniones](https://github.com/ruben-ab99/ISO26-ISO2-3C1.02/wiki/Actas-de-reuniones)
* 🧑‍💻 [Equipo y Roles](https://github.com/ruben-ab99/ISO26-ISO2-3C1.02/wiki/Equipo-Y-Roles)
* 🧠 [Autoevaluación y Experiencia del Equipo](https://github.com/ruben-ab99/ISO26-ISO2-3C1.02/wiki/Autoevaluacion-y-experiencia)

### Herramientas Externas de Control
* 📊 **[Registro de Horas e Imputaciones por Iteración y CU (Google Sheets)](https://docs.google.com/spreadsheets/d/1fEBhPdDd-LXQj4dvXwR_OIvZFTZHa_tyAf7eHTzlR40/edit?gid=0#gid=0)** — *Desglose de horas estimadas vs. horas reales imputadas.*
* 📌 **[Tablero Kanban del Proyecto (GitHub Projects)](https://github.com/users/ruben-ab99/projects/3)** — *Trazabilidad de issues, ramas y Pull Requests.*

---

## 👥 Equipo 3C1.02
| Integrante | Rol Principal |
| :--- | :--- |
| **Rubén Alamino Borrallo** | Coordinación y Responsable de Wiki |
| **Álvaro Meléndez Rodríguez** | Experto en GitHub y Git Flow |
| **Javier Casasola Indiano** | Experto en GitHub y Git Flow |
| **Raúl Martínez Villacañas** | Experto en Maven y Arquitectura |
| **Silviu-Daniel Zamfir** | Experto en Maven y Arquitectura |
| **Álvaro Martínez Gutiérrez** | Secretario (Actas) y apoyo en Maven/Arquitectura |