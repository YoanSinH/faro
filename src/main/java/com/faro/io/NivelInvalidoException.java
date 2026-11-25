package com.faro.io;

/**
 * Un nivel no se pudo leer o no cumple las reglas del formato.
 *
 * <p>Es una excepcion sin marcar porque un archivo de nivel roto es un error de programacion
 * del contenido, no una condicion que el juego deba recuperar en tiempo de ejecucion.</p>
 */
public class NivelInvalidoException extends RuntimeException {

    /**
     * Crea la excepcion conservando la causa original.
     *
     * @param mensaje descripcion del problema, con el archivo involucrado
     * @param causa   excepcion que origino el fallo
     */
    public NivelInvalidoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    /**
     * Crea la excepcion con una descripcion del problema.
     *
     * @param mensaje descripcion del problema, con el archivo involucrado
     */
    public NivelInvalidoException(String mensaje) {
        super(mensaje);
    }
}
