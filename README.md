# Payment Testing System

[![Payment Testing CI](https://github.com/amelipovea/payment-testing-system/actions/workflows/ci.yml/badge.svg)](https://github.com/amelipovea/payment-testing-system/actions/workflows/ci.yml)

Proyecto académico de estrategias de pruebas de software aplicado a un sistema simplificado de gestión y autorización de pagos para comercios electrónicos.

El proyecto reúne tres ejercicios independientes dentro de una aplicación Spring Boot, con el objetivo de evaluar reglas de negocio, persistencia de datos y comunicación con servicios externos mediante diferentes estrategias de pruebas.

## 1. Ejercicios implementados

### Ejercicio A — Pruebas unitarias y mutation testing

Implementación de un servicio de cálculo de comisiones según el monto de una transacción.

| Monto | Comisión |
|---|---:|
| Mayor a $0 y menor a $100 | 3 % |
| Desde $100 hasta menos de $500 | 2 % |
| Desde $500 en adelante | 1 % |

Se utilizaron JUnit 5 y Mockito para comprobar las reglas de negocio, los valores límite, el redondeo y los montos inválidos. Las pruebas siguen la estructura Arrange, Act, Assert (AAA).

La calidad de las pruebas se evaluó mediante PIT Mutation Testing.

### Ejercicio B — Pruebas de integración y persistencia

Implementación de una entidad y un repositorio de transacciones mediante Spring Data JPA.

Se desarrollaron ocho escenarios de prueba utilizando `@DataJpaTest`, incluyendo almacenamiento, consultas por rango de fechas, inclusión de límites y ordenamiento cronológico.

Los mismos escenarios se ejecutaron sobre H2 y PostgreSQL mediante Testcontainers, reutilizando una clase base común.

### Ejercicio C — Contratos y simulación de API

Implementación de un cliente HTTP mediante Spring RestClient para consumir el endpoint `POST /payments/authorize`.

Se utilizó Pact para definir el contrato de comunicación y WireMock para simular las respuestas de la pasarela de pagos.

| Escenario | HTTP | Pact | WireMock |
|---|---:|---|---|
| Pago autorizado | 200 | Sí | Sí |
| Fondos insuficientes | 402 | Sí | Sí |
| Monto inválido | 400 | Sí | Sí |
| Error interno del servidor | 500 | — | Sí |

## 2. Tecnologías utilizadas

| Categoría | Tecnología |
|---|---|
| Lenguaje | Java 21 |
| Framework | Spring Boot 3.5.16 |
| Gestión de dependencias | Maven |
| Pruebas unitarias | JUnit 5, Mockito |
| Mutation testing | PIT |
| Persistencia | Spring Data JPA |
| Bases de datos | H2, PostgreSQL 16 |
| Contenedores | Docker, Testcontainers |
| Pruebas de contratos | Pact JVM |
| Simulación HTTP | WireMock |
| Cliente HTTP | Spring RestClient |
| Ejecución de pruebas | Maven Surefire y Failsafe |
| Integración continua | GitHub Actions |
| Entorno de desarrollo | Visual Studio Code |

## 3. Estructura del proyecto

```text
payment-testing-system/
├── .github/
│   └── workflows/
│       └── ci.yml
├── docs/
│   └── informe-de-pruebas.md
├── evidencias/
│   ├── ejercicio-a/
│   ├── ejercicio-b/
│   ├── ejercicio-c/
│   ├── general/
│   └── ci/
├── src/
│   ├── main/
│   │   ├── java/com/payment/
│   │   │   ├── commission/
│   │   │   ├── transaction/
│   │   │   ├── payment/
│   │   │   └── PaymentTestingSystemApplication.java
│   │   └── resources/
│   └── test/
│       └── java/com/payment/
│           ├── commission/
│           ├── transaction/
│           └── payment/
├── pom.xml
├── .gitignore
└── README.md
```

## 4. Requisitos de ejecución

- Java JDK 21.
- Maven 3.9.x.
- Git.
- Docker en funcionamiento para las pruebas con PostgreSQL.
- Visual Studio Code con Extension Pack for Java (opcional).

No es necesario instalar PostgreSQL, Pact ni WireMock de manera independiente.

## 5. Instalación

Clonar el repositorio:

```bash
git clone https://github.com/amelipovea/payment-testing-system.git
cd payment-testing-system
```

Comprobar el entorno:

```bash
java -version
mvn --version
docker version
```

Maven descargará automáticamente las dependencias necesarias durante la primera ejecución.

## 6. Ejecución de pruebas

### Pruebas habituales sin Docker

```bash
mvn clean test
```

Ejecuta 34 pruebas mediante Maven Surefire, incluyendo pruebas unitarias, integración con H2, Pact, WireMock e inicialización de Spring Boot.

### Ejercicio A — Pruebas unitarias

```bash
mvn "-Dtest=CommissionServiceTest,DefaultCommissionRateProviderTest" test
```

### Ejercicio A — Mutation testing

```bash
mvn clean test pitest:mutationCoverage
```

El reporte HTML se genera en:

`target/pit-reports/index.html`

### Ejercicio B — Integración con H2

```bash
mvn "-Dtest=TransactionRepositoryH2Test" test
```

### Ejercicio B — Integración con PostgreSQL

Con Docker en funcionamiento:

```bash
mvn "-Dit.test=TransactionRepositoryPostgresIT" verify
```

Testcontainers inicia automáticamente una instancia temporal de PostgreSQL. Este comando también ejecuta las pruebas habituales mediante Surefire.

### Ejercicio C — Pact

```bash
mvn "-Dtest=PaymentClientPactTest" test
```

El contrato generado se encuentra en:

`target/pacts/PaymentTestingSystem-PaymentGateway.json`

### Ejercicio C — WireMock

```bash
mvn "-Dtest=PaymentClientWireMockTest" test
```

### Ejecución completa

Con Docker en funcionamiento:

```bash
mvn clean verify pitest:mutationCoverage
```

Este comando ejecuta todas las pruebas del proyecto y el análisis de mutación.

## 7. Resultados de validación

| Grupo de pruebas | Ejecutadas | Exitosas |
|---|---:|---:|
| JUnit y Mockito | 18 | 18 |
| Integración con H2 | 8 | 8 |
| PostgreSQL y Testcontainers | 8 | 8 |
| Pact | 3 | 3 |
| WireMock | 4 | 4 |
| Inicialización de Spring Boot | 1 | 1 |
| **Total** | **42** | **42** |

Las pruebas finalizaron sin fallos, errores ni casos omitidos.

### Resultados de PIT

| Indicador | Resultado |
|---|---:|
| Cobertura de líneas de las clases analizadas | 21/21 (100 %) |
| Mutantes generados | 12 |
| Mutantes eliminados | 12 |
| Mutantes supervivientes | 0 |
| Mutantes sin cobertura | 0 |
| Mutation score | 100 % |
| Fortaleza de las pruebas | 100 % |

El análisis de mutación se limita a las clases del módulo de comisiones.

## 8. Integración continua

Se configuró un workflow mediante GitHub Actions que automatiza la compilación, la ejecución de pruebas y el análisis de mutación en un entorno Ubuntu con Java 21.

El workflow se ejecuta al realizar cambios en la rama `main`, al crear o actualizar Pull Requests dirigidos a esta rama o mediante una ejecución manual.

Los siguientes reportes se publican como artefactos descargables:

- `surefire-reports`
- `failsafe-reports`
- `pitest-report`
- `pact-contracts`

Los artefactos tienen un periodo de retención configurado de 30 días.

Las ejecuciones pueden consultarse en la sección [GitHub Actions](https://github.com/amelipovea/payment-testing-system/actions).

## 9. Documentación y evidencias

| Recurso | Ubicación |
|---|---|
| Informe de implementación y resultados | [Informe de pruebas](docs/informe-de-pruebas.md) |
| Pruebas unitarias y reportes PIT | [Ejercicio A](evidencias/ejercicio-a/) |
| Pruebas con H2 y PostgreSQL | [Ejercicio B](evidencias/ejercicio-b/) |
| Pact, WireMock y contrato JSON | [Ejercicio C](evidencias/ejercicio-c/) |
| Validación completa | [Evidencias generales](evidencias/general/) |
| Integración continua | [Evidencias CI](evidencias/ci/) |


## 10. Alcance y limitaciones

El proyecto tiene fines académicos y se centra en la aplicación de estrategias de pruebas de software.

No se realizan pagos reales ni se implementa una pasarela de pagos funcional. Las pruebas HTTP se ejecutan mediante servidores simulados y el contrato Pact se verifica únicamente desde la perspectiva del consumidor.

## 11. Declaratoria de uso de IA

Durante el desarrollo de este proyecto se utilizó ChatGPT como herramienta de apoyo para la generación y revisión de código, la elaboración de casos de prueba, la resolución de problemas técnicos y la redacción de la documentación.

Las propuestas generadas fueron revisadas, implementadas y validadas progresivamente por la autora, así como la interpretación de los resultados obtenidos.

La ejecución de las pruebas, la comprobación de los resultados, la recopilación de evidencias y la gestión del repositorio se realizaron directamente durante el desarrollo del proyecto. Los resultados presentados corresponden a ejecuciones reales, tanto en el entorno local como en GitHub Actions.