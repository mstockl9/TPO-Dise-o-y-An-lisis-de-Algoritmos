# TPO Programación III — Red social universitaria

### Deploy End: https://tpo-diseno-y-analisis-de-algoritmos.onrender.com/#difusion

**Equipo: los aJAVAdos**

| Integrante | GitHub |
|---|---|
| Alexis | [@Alexis-9](https://github.com/Alexis-9) |
| Ralph | [@ralphjacoby1-web](https://github.com/ralphjacoby1-web) |
| Martín | [@mstockl9](https://github.com/mstockl9) |

Propuesta elegida: **Propuesta 1 — Red social universitaria para la colaboración**.

La plataforma administra usuarios, publicaciones, vínculos entre usuarios e iniciativas universitarias, y resuelve cada funcionalidad con una estrategia de diseño de algoritmos vista en la materia.

---

## Funcionalidades de la primera etapa

| # | Funcionalidad | Estrategia | Algoritmo |
|---|---|---|---|
| 1 | Organización del muro de publicaciones | Divide y Conquista | MergeSort genérico y estable |
| 2 | Cadena de difusión más rápida | Greedy | Dijkstra (versión de la Clase 4) |
| 3 | Selección de iniciativas para financiar | Programación Dinámica | Mochila 0/1 con reconstrucción |

### 1. Muro de publicaciones
Ordena las publicaciones por fecha (más reciente primero) o por relevancia (`reacciones + 3 × comentarios`). En los empates gana la más reciente y después el id menor. No usa métodos de ordenamiento nativos; se implementa mediante algoritmos sobre colecciones.

### 2. Cadena de difusión más rápida
Dados un origen y un destino, calcula la cadena de menor tiempo total, los usuarios que la forman y el tiempo en minutos. Los vínculos son dirigidos y tienen tiempo positivo. Si el destino no es alcanzable, informa la situación sin errores.

### 3. Selección de iniciativas
Con un presupuesto limitado, elige el conjunto de iniciativas de mayor impacto total sin superarlo. Cada iniciativa se financia completa y una sola vez. Muestra las iniciativas elegidas, el costo total y el beneficio acumulado.

---

## Segunda etapa

| # | Funcionalidad | Estrategia | Algoritmo | Pestaña web | Consola |
|---|---|---|---|---|---|
| A1 | Consultas de difusión entre todos los usuarios | Programación Dinámica | Floyd | Consultas | 7 y 8 |
| B3 | Cadenas alternativas de difusión | Backtracking | Búsqueda de todas las cadenas con podas | Alternativas | 9 |
| B4 | Asignación de moderadores | Branch and Bound | Cota inferior + mejor solución conocida | Moderadores | 10 |

- **Consultas**: Floyd corre una vez sobre la red y el resultado queda guardado; la tabla de todos los pares y cada consulta salen de esas matrices. Solo se recalcula si cambió la red.
- **Alternativas**: con origen, destino, tiempo máximo, límite de intermediarios y usuarios excluidos (se marcan en el panel o con un click en el grafo), lista todas las cadenas válidas y resalta la de menor tiempo.
- **Moderadores**: tabla de costos editable; resalta la asignación de menor costo total y explica los criterios de poda.

---

## Extensión TPO

### Organización de una gira universitaria de actividades académicas

Dado un conjunto de actividades en distintas localidades, con un respectivo puntaje de interés institucional, conectados por recorridos entre sí, se busca el camino y el orden de actividades que maximice la cantidad de puntaje institucional obtenido, 
y un número determinado de integrantes con distintos perfiles, teniendo en cuenta que ni la duración y costo de las actividades, ni el tiempo y costo de los recorridos entre ellas pueden superar el presupuesto y duración máxima del recorrido definido por la universidad.

Se usa la estrategia de Branch and Bound para ir trabajando los caminos y ordenes de actividades más prometedoras, podando aquellos que no cumplan con las condiciones impuestas de presupuesto, tiempo máximo, número de integrantes,
franja horaria, perfiles, etc.

## Estructura del proyecto

```text
src/
├── main/
│   ├── java/
│   │   ├── Main.java
│   │   ├── algoritmos/
│   │   │   ├── ...
│   │   ├── datos/
│   │   │   ├── DatosDemo.java
│   │   │   └── Plataforma.java
│   │   ├── model/
│   │   │   ├── ...
│   │   ├── service/
│   │   │   ├── ...
│   │   ├── view/
│   │   │   └── MenuConsola.java
│   │   └── web/
│   │       ├── ApiServer.java
│   │       └── controller/
│   └── resources/
│       └── ...
└── test/
    └── java/
        ├── algoritmos/
        ├── datos/
        └── service/
```

---

## Cómo ejecutarlo

Requisitos: Java 17+ y Maven.

```bash
# Compilar y correr los tests
mvn test

# Levantar la aplicación web
mvn compile exec:java
```

Después abrir `http://localhost:7070` en el navegador. La aplicación arranca con los datos de `DatosDemo` y desde el frontend se pueden cargar y borrar usuarios, vínculos, publicaciones e iniciativas.

---

## Tests

Los tests JUnit cubren los services de las siete funcionalidades:

- `MuroServiceTest` — orden por fecha y por relevancia, desempates
- `DifusionServiceTest` — cadena mínima, destino inalcanzable, traza de decisiones
- `IniciativasServiceTest` — selección óptima, presupuesto insuficiente, caso Greedy vs. PD
- `ConsultasDifusionServiceTest` — consultas entre pares con Floyd, pares sin cadena, recálculo al cambiar la red
- `CadenasAlternativasServiceTest` — todas las cadenas dentro del tiempo, límite de intermediarios, excluidos
- `AsignacionServiceTest` — óptimo que mejora la solución greedy inicial, cupo insuficiente, costos faltantes
- `PlanificacionServiceTest` — cambia la solución óptima si disminuye el presupuesto, el tiempo máximo, giras sin perfiles
---
