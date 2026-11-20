package com.faro.herramientas;

import com.faro.motor.Avanzar;
import com.faro.motor.Encender;
import com.faro.motor.Girar;
import com.faro.motor.Instruccion;
import com.faro.motor.Programa;

import java.util.ArrayList;
import java.util.List;

/** Convierte acciones sueltas (las que devuelve el solucionador) en un programa ejecutable. */
public final class Programas {

    private Programas() {
    }

    public static Programa desdeAcciones(List<Solucionador.Accion> acciones) {
        List<Instruccion> bloques = new ArrayList<>(acciones.size());
        for (Solucionador.Accion accion : acciones) {
            bloques.add(switch (accion) {
                case GIRAR_IZQ -> Girar.IZQUIERDA;
                case GIRAR_DER -> Girar.DERECHA;
                case AVANZAR -> Avanzar.INSTANCIA;
                case ENCENDER -> Encender.INSTANCIA;
            });
        }
        return new Programa(bloques);
    }
}
