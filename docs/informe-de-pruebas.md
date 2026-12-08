# Informe de estrategias de pruebas de software

## Ejercicio A — Pruebas unitarias y mutation testing

### Implementación

Se implementó un servicio encargado de calcular las comisiones de las transacciones según tres tramos. Se utilizó BigDecimal para garantizar la precisión de los cálculos monetarios y RoundingMode.HALF_UP para redondear los resultados a dos decimales.

El proveedor de tasas se implementó como una dependencia independiente, lo que permitió utilizar Mockito para aislar la lógica de cálculo durante las pruebas unitarias.

### Pruebas unitarias

Se implementaron 18 casos de prueba utilizando JUnit 5 y Mockito, siguiendo la estructura Arrange, Act y Assert.

| Categoría | Casos de prueba |
|---|---:|
| Valores representativos | 3 |
| Valores límite | 6 |
| Redondeo y precisión decimal | 3 |
| Montos inválidos | 3 |
| Proveedor de tasas | 3 |
| Total | 18 |

Las pruebas se ejecutaron exitosamente, sin fallos ni errores.

### Resultados de mutation testing

Se utilizó PIT 1.22.1 para evaluar la efectividad de las pruebas unitarias del módulo de comisiones.

| Indicador | Resultado |
|---|---:|
| Clases analizadas | 2 |
| Cobertura de líneas | 100 % (21/21) |
| Cobertura de mutación | 100 % (12/12) |
| Fortaleza de las pruebas | 100 % |
| Mutantes generados | 12 |
| Mutantes eliminados | 12 |
| Mutantes supervivientes | 0 |
| Mutantes sin cobertura | 0 |

### Análisis de resultados

Las pruebas detectaron todas las mutaciones generadas por PIT. Los casos límite permitieron comprobar el comportamiento del servicio alrededor de los umbrales, mientras que las pruebas de validación y redondeo verificaron las reglas de negocio establecidas.

No se identificaron mutantes supervivientes ni mutaciones sin cobertura. Por este motivo, no fue necesario incorporar nuevas pruebas después del análisis de mutación.

Los resultados se limitan a las clases analizadas y a los operadores de mutación utilizados, por lo que no garantizan la ausencia total de errores en el sistema.

### Evidencias

Las capturas de las ejecuciones y los reportes HTML y XML generados por PIT se encuentran en la carpeta `evidencias/ejercicio-a/`.
### Resultados y análisis de mutation testing

Se utilizó PIT 1.22.1 para evaluar la efectividad de las pruebas unitarias del módulo de comisiones. El análisis obtuvo una cobertura de líneas del 100 %, correspondiente a 21 de 21 líneas, y una cobertura de mutación del 100 %.

La herramienta generó 12 mutantes, de los cuales todos fueron eliminados por las pruebas implementadas. No se identificaron mutantes supervivientes ni mutaciones sin cobertura.

Estos resultados evidencian la capacidad de las pruebas para detectar modificaciones incorrectas en la lógica de negocio. La inclusión de valores límite, casos de redondeo, montos inválidos y verificaciones del proveedor de tasas contribuyó a fortalecer el conjunto de pruebas.

Debido a que no se encontraron mutantes supervivientes, no fue necesario incorporar casos adicionales después de ejecutar PIT. Sin embargo, los resultados se limitan a las clases analizadas y a los operadores de mutación utilizados, por lo que no garantizan la ausencia total de errores.

## Ejercicio B — Pruebas de integración y persistencia

### Implementación

Se implementó la entidad Transaction para representar las transacciones del sistema y se utilizó Spring Data JPA para gestionar su persistencia. El repositorio permite consultar transacciones dentro de un rango de fechas, incluyendo ambos extremos y ordenando los resultados cronológicamente.

Para representar los valores monetarios se utilizó BigDecimal, mientras que las fechas se manejaron mediante LocalDate. Los estados de las transacciones se almacenaron utilizando una enumeración.

### Pruebas de integración

Se utilizó la anotación @DataJpaTest para configurar un entorno de pruebas enfocado en la capa de persistencia. Los escenarios se definieron en una clase abstracta común, permitiendo reutilizar las mismas pruebas en H2 y PostgreSQL.

Inicialmente se utilizó H2 como base de datos embebida. Posteriormente, se incorporó PostgreSQL mediante Testcontainers y Docker, sin modificar los escenarios de prueba.

| Caso de prueba | H2 | PostgreSQL |
|---|---|---|
| Almacenamiento y recuperación de transacciones | Exitoso | Exitoso |
| Consulta por rango de fechas | Exitoso | Exitoso |
| Inclusión de la fecha inicial | Exitoso | Exitoso |
| Inclusión de la fecha final | Exitoso | Exitoso |
| Exclusión de fechas fuera del intervalo | Exitoso | Exitoso |
| Consulta de un único día | Exitoso | Exitoso |
| Consulta sin resultados | Exitoso | Exitoso |
| Ordenamiento cronológico | Exitoso | Exitoso |
| Total de pruebas exitosas | 8/8 | 8/8 |

### Configuración de la ejecución

Se utilizaron Maven Surefire y Failsafe para separar las pruebas según sus necesidades de infraestructura.

Surefire ejecuta las pruebas unitarias y las pruebas de integración con H2, mientras que Failsafe ejecuta las pruebas de PostgreSQL mediante Testcontainers. Esta separación permite realizar las pruebas habituales sin necesidad de mantener Docker en ejecución.

### Análisis de resultados

Los ocho escenarios se ejecutaron exitosamente en ambos motores de base de datos. Esto permitió comprobar que las operaciones de persistencia y las consultas por rango de fechas presentan un comportamiento consistente dentro del alcance evaluado.

H2 facilitó la ejecución rápida de las pruebas durante el desarrollo, mientras que PostgreSQL permitió validar el comportamiento del repositorio en un motor de base de datos utilizado en entornos reales.

La reutilización de los escenarios evitó la duplicación de código y facilitó la comparación de los resultados.

Durante la implementación se identificó un problema relacionado con la ausencia de una transacción activa en las pruebas heredadas. Este inconveniente se resolvió incorporando explícitamente la anotación @Transactional en la clase abstracta.

### Limitaciones

Las pruebas se enfocaron en las operaciones de almacenamiento y consulta por fechas. No se evaluaron aspectos como la concurrencia, el rendimiento bajo grandes volúmenes de datos ni la recuperación ante fallos de conexión.

### Evidencias

Las capturas de ejecución y los reportes generados por Surefire y Failsafe se encuentran en la carpeta `evidencias/ejercicio-b/`.

## Ejercicio C — Pruebas de contratos y simulación de servicios HTTP

### Implementación

Se implementó un cliente HTTP mediante Spring RestClient para establecer la comunicación con una pasarela de pagos externa. El cliente realiza solicitudes POST al endpoint `/payments/authorize` y procesa las respuestas según su código de estado HTTP.

Se definieron objetos para representar los datos de solicitud y respuesta, utilizando el formato JSON para el intercambio de información.

### Pruebas de contratos con Pact

Se utilizó Pact JVM para definir y comprobar el contrato de comunicación entre el consumidor PaymentTestingSystem y el proveedor PaymentGateway.

Se establecieron tres interacciones que incluyen escenarios de autorización exitosa, rechazo por fondos insuficientes y solicitudes con montos inválidos.

Las pruebas comprobaron el método HTTP, la ruta del endpoint, los encabezados, el contenido de las solicitudes y las respuestas esperadas. Como resultado, se generó un contrato JSON utilizando la especificación Pact V3.

### Simulación mediante WireMock

Se utilizó WireMock para simular el comportamiento de la pasarela de pagos y evaluar la respuesta del cliente HTTP ante diferentes situaciones.

Además de los tres escenarios definidos en Pact, se incorporó un caso de error interno del servidor para comprobar que el cliente maneja correctamente los errores HTTP inesperados.

### Resultados

| Escenario | Código HTTP | Pact | WireMock |
|---|---:|---|---|
| Pago autorizado | 200 | Exitoso | Exitoso |
| Fondos insuficientes | 402 | Exitoso | Exitoso |
| Monto inválido | 400 | Exitoso | Exitoso |
| Error interno del servidor | 500 | No evaluado | Exitoso |
| Total | | 3/3 | 4/4 |

### Análisis de resultados

Las siete pruebas se ejecutaron exitosamente. Se comprobó que el cliente construye correctamente las solicitudes HTTP y procesa las respuestas de acuerdo con los escenarios establecidos.

Pact permitió formalizar las expectativas de comunicación desde la perspectiva del consumidor mediante un contrato reutilizable. Por otra parte, WireMock facilitó la simulación independiente del servicio externo y la comprobación del comportamiento del cliente ante diferentes respuestas.

El escenario adicional HTTP 500 permitió verificar que los errores inesperados del servidor generan una excepción, diferenciándolos de las respuestas de negocio previstas.

### Limitaciones

Las pruebas se realizaron utilizando servidores simulados. No se implementó una pasarela de pagos real ni se realizaron transacciones monetarias.

El contrato Pact fue comprobado desde el consumidor, pero no se realizó una verificación contra una implementación real del proveedor. Tampoco se evaluaron aspectos como tiempos de espera, reintentos o rendimiento de la comunicación HTTP.

### Evidencias

Las capturas de ejecución, los reportes de pruebas y el contrato JSON generado por Pact se encuentran en la carpeta `evidencias/ejercicio-c/`.

## Integración continua

Como complemento a los ejercicios planteados, se implementó un proceso de integración continua mediante GitHub Actions.

Se configuró un workflow que prepara un entorno Ubuntu con Java 21, compila el proyecto y ejecuta las pruebas mediante Maven. Las pruebas de integración con PostgreSQL utilizan Testcontainers para iniciar automáticamente la base de datos.

También se incorporó la publicación de reportes como artefactos descargables. Esto facilita la consulta de resultados de Surefire, Failsafe, PIT y Pact, incluso cuando se producen fallos durante la ejecución y existen reportes disponibles.

La ejecución exitosa del workflow permitió comprobar el funcionamiento del proyecto en un entorno independiente del equipo utilizado para su desarrollo.

## Resultados generales

| Estrategia de pruebas | Ejecutadas | Exitosas | Fallidas |
|---|---:|---:|---:|
| Pruebas unitarias | 18 | 18 | 0 |
| Integración con H2 | 8 | 8 | 0 |
| Integración con PostgreSQL | 8 | 8 | 0 |
| Contratos con Pact | 3 | 3 | 0 |
| Simulación con WireMock | 4 | 4 | 0 |
| Inicialización de Spring Boot | 1 | 1 | 0 |
| Total | 42 | 42 | 0 |

La validación completa del proyecto finalizó exitosamente en el entorno local. También se comprobó su ejecución mediante GitHub Actions.

El análisis de mutación obtuvo una cobertura del 100 % en las clases evaluadas del módulo de comisiones. Los doce mutantes generados fueron eliminados, sin identificar mutantes supervivientes ni mutantes sin cobertura.

| Indicador | Entorno local | GitHub Actions |
|---|---:|---:|
| Sistema operativo | Windows | Ubuntu |
| Cobertura de líneas analizadas por PIT | 100 % | 100 % |
| Mutantes eliminados | 12/12 | 12/12 |
| Mutation score | 100 % | 100 % |
| Tiempo de ejecución de Maven | 18,700 s | 31,933 s |
| Resultado de compilación | Exitoso | Exitoso |

Los tiempos corresponden a las ejecuciones registradas como evidencias y pueden variar según las características de cada entorno.

## Conclusiones

1. Las pruebas unitarias permitieron comprobar las reglas de negocio del cálculo de comisiones, especialmente en los valores límite y los casos de redondeo. El uso de Mockito facilitó el aislamiento de las dependencias, mientras que PIT permitió evaluar la capacidad de las pruebas para detectar modificaciones en la lógica del servicio.

2. Las pruebas de integración permitieron verificar el comportamiento del repositorio de transacciones utilizando dos motores de bases de datos. La reutilización de los mismos escenarios en H2 y PostgreSQL facilitó la comparación de resultados y redujo la duplicación de código.

3. Pact y WireMock permitieron evaluar la comunicación con un servicio externo sin depender de una pasarela de pagos real. Ambas herramientas demostraron ser complementarias, ya que una permitió establecer las expectativas del contrato y la otra comprobar el comportamiento del cliente HTTP ante diferentes respuestas.

4. La integración continua permitió automatizar la validación del proyecto y comprobar su funcionamiento en un entorno diferente al de desarrollo. La publicación de reportes y el uso progresivo de commits facilitaron la trazabilidad de los cambios y la consulta de los resultados.

## Lecciones aprendidas

El desarrollo de las pruebas permitió comprender que una cobertura elevada no garantiza por sí sola la calidad de un conjunto de pruebas. Es necesario seleccionar escenarios representativos y comprobar que las pruebas puedan detectar errores en las reglas de negocio.

También se identificó la importancia de combinar diferentes estrategias de pruebas. Cada una permite evaluar aspectos específicos del sistema y aporta un nivel distinto de confianza sobre su funcionamiento.

Finalmente, la automatización y el control de versiones demostraron ser elementos importantes para mantener un proceso de desarrollo organizado, reproducible y fácil de verificar.