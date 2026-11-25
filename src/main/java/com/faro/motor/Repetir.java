package com.faro.motor;

import java.util.List;

/**
 * Repite entre 2 y 8 veces el cuerpo que tiene adentro.
 *
 * <p>Es un bloque compuesto: cuenta como un bloque propio mas los que contiene. Su razon de
 * ser es el capitulo 3, donde el presupuesto no alcanza para escribir cada paso y el jugador
 * se ve obligado a encontrar el patron.</p>
 *
 * @param veces cantidad de vueltas, entre 2 y 8
 * @param cuerpo instrucciones que se repiten
 */
public record Repetir(int veces, List<Instruccion> cuerpo) implements Instruccion {

    /**
     * Valida las vueltas y copia el cuerpo para que el bloque sea inmutable.
     *
     * @throws IllegalArgumentException si las vueltas estan fuera de rango o el cuerpo esta vacio
     */
    public Repetir {
        if (veces < 2 || veces > 8) {
            throw new IllegalArgumentException("repetir acepta de 2 a 8 vueltas, no " + veces);
        }
        cuerpo = List.copyOf(cuerpo);
        if (cuerpo.isEmpty()) {
            throw new IllegalArgumentException("repetir no puede tener el cuerpo vacio");
        }
    }

    /**
     * Crea un bloque de repeticion a partir de las instrucciones del cuerpo.
     *
     * @param veces        cantidad de vueltas
     * @param instrucciones instrucciones que se repiten
     * @return el bloque armado
     */
    public static Repetir de(int veces, Instruccion... instrucciones) {
        return new Repetir(veces, List.of(instrucciones));
    }

    /**
     * Ejecuta el cuerpo la cantidad de veces indicada, de forma recursiva.
     *
     * <p>Corta si alguna instruccion produce un choque: no tiene sentido seguir moviendo a un
     * farero que ya se detuvo.</p>
     *
     * @param contexto estado del juego que la instruccion modifica
     */
    @Override
    public void ejecutar(Contexto contexto) {
        for (int vuelta = 0; vuelta < veces; vuelta++) {
            for (Instruccion instruccion : cuerpo) {
                instruccion.ejecutar(contexto);
                if (contexto.huboChoque()) {
                    return;
                }
            }
        }
    }

    /**
     * Cuenta el bloque de control mas los bloques del cuerpo.
     *
     * @return la cantidad de bloques que consume
     */
    @Override
    public int bloques() {
        return 1 + cuerpo.stream().mapToInt(Instruccion::bloques).sum();
    }

    /**
     * Devuelve las instrucciones del cuerpo.
     *
     * @return lista inmutable del cuerpo
     */
    @Override
    public List<Instruccion> hijos() {
        return cuerpo;
    }

    /**
     * Devuelve el nombre del bloque.
     *
     * @return el texto {@code "repetir N"}
     */
    @Override
    public String texto() {
        return "repetir " + veces;
    }
}
