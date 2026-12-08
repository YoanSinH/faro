# FARO - juego de puzles de programacion

Juego de puzles de programacion para *Paradigmas de programacion*.
El jugador no mueve al personaje: escribe el programa que lo mueve, lo ejecuta y corrige el plan
cuando falla.

Incluye el **motor** (modelo, interprete del lenguaje Luz, solucionador), **doce niveles** de los
capitulos 1 y 2, y la **interfaz grafica en JavaFX** con editor de bloques, niebla y ranking.

## Requisitos

| Herramienta | Version |
|---|---|
| JDK | 27 (ultima version de Java, GA 15-sep-2026) |
| Maven | 3.10 o superior |

## Como correr

```bash
mvn test                                                        # 59 pruebas
mvn javafx:run                                                  # abre el juego

# la consola del motor sigue disponible
mvn exec:java -Dexec.mainClass=com.faro.App -Dexec.args="verificar"
mvn exec:java -Dexec.mainClass=com.faro.App -Dexec.args="mostrar 3"
mvn exec:java -Dexec.mainClass=com.faro.App -Dexec.args="resolver 6"
```

Si JavaFX se queja del module path, el lanzador alternativo funciona igual:

```bash
mvn exec:java -Dexec.mainClass=com.faro.vista.Lanzador
```

## Que hay hecho

- Modelo del tablero inmutable: celdas, faros, base y posicion inicial.
- Las cinco instrucciones del lenguaje Luz como jerarquia `sealed`: `avanzar`, `girar izq/der`,
  `encender`, `repetir` y `si ... si_no`, con los tres sensores.
- Interprete con pila de marcos que ejecuta **de a una instruccion por vez** (`paso()`), que es lo
  que necesita la interfaz para animar la ejecucion.
- Reglas: energia, choque, victoria con regreso a la base, los cuatro estados de fin.
- Formula de puntaje y estrellas de la propuesta, con pruebas.
- Los seis niveles del capitulo 1 en JSON, cargados desde recursos.
- Solucionador por busqueda en anchura que verifica que cada nivel tenga solucion dentro de su
  energia y que el optimo declarado sea realmente el minimo.
- Javadoc completo de la API y sitio generado en `docs/javadoc/`.

## Documentacion

Todo el codigo esta documentado con Javadoc: cada clase, constructor, metodo y constante publica
tiene su comentario, con `@param`, `@return` y `@throws` donde corresponde. El sitio generado se
entrega en `docs/javadoc/`: abrir `docs/javadoc/index.html` en el navegador.

Para regenerarlo:

```bash
mvn javadoc:javadoc     # deja el sitio en target/reports/apidocs
mvn package             # ademas genera el javadoc jar
```

La generacion corre con `doclint` en modo estricto: si a un miembro le falta un `@param` o una
etiqueta esta mal escrita, la compilacion del Javadoc avisa.

## La interfaz

| Pantalla | Que hace |
|---|---|
| Menu | Cuatro accesos: jugar, niveles, como jugar y ranking. |
| Niveles | Doce tarjetas con las estrellas conseguidas. |
| Juego | Tablero con niebla al centro, estado a la izquierda y editor de bloques a la derecha. |
| Resultado | Estrellas, desglose del puntaje y registro de la marca en el ranking. |
| Ranking | Las diez mejores marcas por nivel, guardadas en disco. |

El tablero se dibuja en un lienzo: cada celda se pinta segun el tipo, el farero lleva una flecha con
su orientacion y los faros encendidos abren un halo. La niebla es una regla de la vista: el motor
conoce todo el mapa y la pantalla decide que mostrar.

Las capturas de `docs/capturas/` son las que genera el propio juego con `-Dfaro.captura`.

## Atajos

`Enter` ejecuta o pausa, `Supr` borra el ultimo bloque, `Esc` vuelve a la seleccion de niveles.

## Que falta (Entrega 4)

Capitulos 3 y 4: bucles y condicionales en los niveles, con el editor en arbol que ya soporta el
motor pero que la interfaz todavia no expone.

## Arquitectura

| Paquete | Responsabilidad |
|---|---|
| `com.faro.modelo` | `Tablero`, `Celda`, `Posicion`, `Direccion`, `Nivel`, `Objetivo`. Datos inmutables. |
| `com.faro.motor` | `Contexto` (estado vivo), `Instruccion` y sus cinco implementaciones, `Interprete`, `Programa`, `Evento`, `Resultado`. |
| `com.faro.io` | Lectura de niveles desde JSON con Jackson y validacion del formato. |
| `com.faro.puntaje` | Formula de puntaje y regla de estrellas. |
| `com.faro.herramientas` | `Solucionador` (BFS) y conversion de acciones a programa. |
| `com.faro` | `App`: la consola de esta entrega. |

La vista nunca conoce la regla del juego: le pide un paso al interprete y dibuja el resultado.

## El lenguaje Luz

| Bloque | Que hace | Costo |
|---|---|---|
| `avanzar` | Mueve una celda hacia donde mira. | 1 de energia |
| `girar izq` / `girar der` | Cambia la orientacion 90 grados. | 0 |
| `encender` | Enciende el faro de la celda de enfrente. | 0 |
| `repetir N { ... }` | Repite de 2 a 8 veces el cuerpo. | 0 por vuelta |
| `si <sensor> { ... } si_no { ... }` | Elige una rama segun el sensor. | 0 |

Sensores: `obstaculo adelante`, `faro adelante`, `bateria baja` (menos de un cuarto de la energia).

## Formato de un nivel

```json
{
  "id": 2, "nombre": "El desvio", "tablero": 5,
  "energia": 15, "bloques": 16, "optimo": 12,
  "objetivo": { "faros": 1, "volverALaBase": true },
  "direccion": "E",
  "mapa": [".....", ".....", ".B#F.", ".....", "....."]
}
```

| Simbolo | Significado |
|---|---|
| `.` | tierra |
| `~` | agua (no se pasa) |
| `#` | roca (no se pasa) |
| `B` | base |
| `F` | faro |
| `@` | posicion inicial del farero, si es distinta de la base |

El nivel se valida al cargarse: filas parejas, una sola base, al menos un faro, la cantidad de
faros del mapa igual a la del objetivo y `optimo <= bloques`.

## Los doce niveles

| ID | Nombre | Tablero | Faros | Energia | Bloques | Optimo |
|---|---|---|---|---|---|---|
| 1 | El primer paso | 5x5 | 1 | 10 | 11 | 7 |
| 2 | El desvio | 5x5 | 1 | 15 | 16 | 12 |
| 3 | Dos luces | 7x7 | 2 | 20 | 19 | 15 |
| 4 | La vuelta | 7x7 | 2 | 25 | 21 | 17 |
| 5 | El pasillo | 7x7 | 3 | 30 | 23 | 19 |
| 6 | La vuelta larga | 6x7 | 3 | 35 | 26 | 22 |
| 7 | Dos faros | 9x9 | 2 | 30 | 23 | 19 |
| 8 | El muelle | 9x9 | 2 | 35 | 25 | 21 |
| 9 | La grieta | 9x9 | 2 | 50 | 31 | 27 |
| 10 | Piedra en medio | 9x9 | 3 | 55 | 36 | 32 |
| 11 | Los dos muros | 9x9 | 3 | 65 | 40 | 36 |
| 12 | La travesia | 9x9 | 4 | 65 | 43 | 39 |

La energia de cada nivel es 2,5 veces el costo de la ruta optima: con la ruta perfecta quedan
justo el 60% de la energia, que es lo que pide la tercera estrella.

## Pruebas

51 pruebas con JUnit 6, en seis grupos:

- **Modelo**: lectura del mapa, limites, mapas invalidos.
- **Instrucciones**: avance, choque, giro, encendido y sensores.
- **Control de flujo**: bucles (simples y anidados) y condicionales con sus dos ramas.
- **Interprete**: ejecucion paso a paso, traza de eventos y los cuatro finales posibles.
- **Niveles**: cada nivel se gana con un programa de referencia escrito a mano que usa exactamente
  el optimo declarado, y el solucionador confirma que no hay nada mas corto.
- **Puntaje**: la formula y las estrellas, incluido el ejemplo de 1.047 puntos de la propuesta.

## Nota sobre las versiones

El proyecto se compila con **Java 27**, la ultima version publicada (15-sep-2026). No es una
version LTS: la LTS vigente es Java 25. Si el aula exige LTS, alcanza con cambiar
`maven.compiler.release` en el `pom.xml`: no se usa nada que no exista desde Java 21.
