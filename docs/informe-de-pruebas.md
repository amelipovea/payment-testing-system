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