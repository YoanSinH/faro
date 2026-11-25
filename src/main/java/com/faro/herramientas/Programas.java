package com.faro.herramientas;

import com.faro.motor.Avanzar;
import com.faro.motor.Encender;
import com.faro.motor.Girar;
import com.faro.motor.Instruccion;
import com.faro.motor.Programa;

import java.util.ArrayList;
import java.util.List;

/**
 * Convierte acciones sueltas en un programa ejecutable.
 *
 * <p>Sirve de puente entre el {@link Solucionador}, que devuelve una lista de acciones, y el
 * motor, que ejecuta un {@link Programa}. Asi la consola y las pruebas pueden verificar que la
 * solucion encontrada efectivamente gana el nivel.</p>
 */
public final class Programas {

    /**
     * Clase de utilidades: no se instancia.
     */
    private Programas() {
    }

    /**
     * Arma un programa a partir de la secuencia de acciones.
     *
     * @param acciones acciones en orden de ejecucion
     * @return el programa equivalente
     */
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
