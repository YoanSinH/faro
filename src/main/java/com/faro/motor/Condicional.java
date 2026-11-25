package com.faro.motor;

import java.util.List;

/**
 * Ejecuta una de dos ramas segun lo que responda un sensor.
 *
 * <p>La rama del {@code si_no} puede estar vacia, y en ese caso el bloque no hace nada cuando
 * el sensor no se cumple. La rama del {@code si} si es obligatoria: un condicional vacio no
 * tendria sentido y escondería un error de armado.</p>
 *
 * @param sensor   pregunta que se le hace al mundo
 * @param entonces instrucciones que se ejecutan si la respuesta es verdadera
 * @param siNo     instrucciones que se ejecutan si es falsa, puede estar vacia
 */
public record Condicional(Sensor sensor, List<Instruccion> entonces, List<Instruccion> siNo)
        implements Instruccion {

    /**
     * Copia las ramas y valida que la principal no este vacia.
     *
     * @throws IllegalArgumentException si la rama del {@code si} esta vacia
     */
    public Condicional {
        entonces = List.copyOf(entonces);
        siNo = List.copyOf(siNo);
        if (entonces.isEmpty()) {
            throw new IllegalArgumentException("El 'si' necesita al menos una instruccion");
        }
    }

    /**
     * Crea un condicional con sus dos ramas.
     *
     * @param sensor   pregunta que se le hace al mundo
     * @param entonces rama verdadera
     * @param siNo     rama falsa, puede estar vacia
     * @return el bloque armado
     */
    public static Condicional de(Sensor sensor, List<Instruccion> entonces, List<Instruccion> siNo) {
        return new Condicional(sensor, entonces, siNo);
    }

    /**
     * Evalua el sensor y ejecuta la rama que corresponda.
     *
     * @param contexto estado del juego que la instruccion modifica
     */
    @Override
    public void ejecutar(Contexto contexto) {
        List<Instruccion> rama = sensor.evaluar(contexto) ? entonces : siNo;
        for (Instruccion instruccion : rama) {
            instruccion.ejecutar(contexto);
            if (contexto.huboChoque()) {
                return;
            }
        }
    }

    /**
     * Cuenta el bloque de control y las instrucciones de las dos ramas.
     *
     * @return la cantidad de bloques que consume
     */
    @Override
    public int bloques() {
        return 1 + entonces.stream().mapToInt(Instruccion::bloques).sum()
                + siNo.stream().mapToInt(Instruccion::bloques).sum();
    }

    /**
     * Devuelve las instrucciones de ambas ramas, primero las del {@code si}.
     *
     * @return lista con las instrucciones contenidas
     */
    @Override
    public List<Instruccion> hijos() {
        return java.util.stream.Stream.concat(entonces.stream(), siNo.stream()).toList();
    }

    /**
     * Devuelve el nombre del bloque.
     *
     * @return el texto {@code "si <sensor>"}
     */
    @Override
    public String texto() {
        return "si " + sensor.etiqueta();
    }
}
