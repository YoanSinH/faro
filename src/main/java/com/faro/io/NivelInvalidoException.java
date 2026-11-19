package com.faro.io;

/** Un nivel no se pudo leer o no cumple las reglas del formato. */
public class NivelInvalidoException extends RuntimeException {

    public NivelInvalidoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public NivelInvalidoException(String mensaje) {
        super(mensaje);
    }
}
