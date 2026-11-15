package com.faro.motor;

import java.util.List;

/**
 * Un bloque del lenguaje Luz.
 *
 * La jerarquia es cerrada (sealed): solo estas cinco clases pueden implementarla, asi que el
 * interprete puede recorrerlas con un switch exhaustivo sin ramas por defecto.
 */
public sealed interface Instruccion permits Avanzar, Girar, Encender, Repetir, Condicional {

    /** Ejecuta el bloque completo, de forma recursiva. */
    void ejecutar(Contexto contexto);

    /** Nombre del bloque tal como se muestra en pantalla. */
    String texto();

    /** Cuantos bloques consume del presupuesto del nivel (los de control cuentan los suyos). */
    default int bloques() {
        return 1;
    }

    /** Instrucciones contenidas, para dibujar el arbol del programa. */
    default List<Instruccion> hijos() {
        return List.of();
    }
}
