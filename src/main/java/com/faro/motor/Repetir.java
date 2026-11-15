package com.faro.motor;

import java.util.List;

/** Repite entre 2 y 8 veces el cuerpo que tiene adentro. Cuenta como un bloque mas sus hijos. */
public record Repetir(int veces, List<Instruccion> cuerpo) implements Instruccion {

    public Repetir {
        if (veces < 2 || veces > 8) {
            throw new IllegalArgumentException("repetir acepta de 2 a 8 vueltas, no " + veces);
        }
        cuerpo = List.copyOf(cuerpo);
        if (cuerpo.isEmpty()) {
            throw new IllegalArgumentException("repetir no puede tener el cuerpo vacio");
        }
    }

    public static Repetir de(int veces, Instruccion... instrucciones) {
        return new Repetir(veces, List.of(instrucciones));
    }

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

    @Override
    public int bloques() {
        return 1 + cuerpo.stream().mapToInt(Instruccion::bloques).sum();
    }

    @Override
    public List<Instruccion> hijos() {
        return cuerpo;
    }

    @Override
    public String texto() {
        return "repetir " + veces;
    }
}
