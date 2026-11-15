package com.faro.motor;

import java.util.List;

/** Ejecuta una de dos ramas segun lo que responda el sensor. */
public record Condicional(Sensor sensor, List<Instruccion> entonces, List<Instruccion> siNo)
        implements Instruccion {

    public Condicional {
        entonces = List.copyOf(entonces);
        siNo = List.copyOf(siNo);
        if (entonces.isEmpty()) {
            throw new IllegalArgumentException("El 'si' necesita al menos una instruccion");
        }
    }

    public static Condicional de(Sensor sensor, List<Instruccion> entonces, List<Instruccion> siNo) {
        return new Condicional(sensor, entonces, siNo);
    }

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

    @Override
    public int bloques() {
        return 1 + entonces.stream().mapToInt(Instruccion::bloques).sum()
                + siNo.stream().mapToInt(Instruccion::bloques).sum();
    }

    @Override
    public List<Instruccion> hijos() {
        // Primero las de "entonces" y despues las del "si_no": el orden se conserva para dibujar.
        return java.util.stream.Stream.concat(entonces.stream(), siNo.stream()).toList();
    }

    @Override
    public String texto() {
        return "si " + sensor.etiqueta();
    }
}
