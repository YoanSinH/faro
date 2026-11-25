package com.faro.motor;

import java.util.List;

/**
 * Un bloque del lenguaje Luz.
 *
 * <p>La jerarquia es cerrada ({@code sealed}): solo estas cinco clases pueden implementarla,
 * asi que el interprete puede recorrerlas con un {@code switch} exhaustivo sin rama por
 * defecto. Agregar una instruccion nueva rompe la compilacion del interprete, que es
 * justamente lo que se busca.</p>
 */
public sealed interface Instruccion permits Avanzar, Girar, Encender, Repetir, Condicional {

    /**
     * Ejecuta el bloque completo, de forma recursiva.
     *
     * <p>Es la version directa, util para pruebas y para programas cortos. El
     * {@link Interprete} no la usa con los bloques de control: los desarma el mismo para poder
     * avanzar de a un paso.</p>
     *
     * @param contexto estado del juego que la instruccion modifica
     */
    void ejecutar(Contexto contexto);

    /**
     * Devuelve el nombre del bloque tal como se muestra en pantalla.
     *
     * @return el texto del bloque, por ejemplo {@code "avanzar"} o {@code "repetir 4"}
     */
    String texto();

    /**
     * Indica cuantos bloques consume del presupuesto del nivel.
     *
     * <p>Los bloques de control cuentan los suyos: un {@code repetir} con tres instrucciones
     * adentro gasta cuatro. Esa es la regla que obliga al jugador a elegir entre escribir y
     * repetir.</p>
     *
     * @return la cantidad de bloques
     */
    default int bloques() {
        return 1;
    }

    /**
     * Devuelve las instrucciones contenidas, si las hay.
     *
     * <p>Sirve para dibujar el arbol del programa y para contar bloques sin conocer cada clase
     * por separado.</p>
     *
     * @return lista de instrucciones hijas, o vacia si el bloque es atomico
     */
    default List<Instruccion> hijos() {
        return List.of();
    }
}
