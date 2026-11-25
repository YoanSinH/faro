package com.faro.motor;

/**
 * Como termino, o como va, una ejecucion.
 *
 * <p>Son cinco valores y no dos porque el juego necesita distinguir los motivos del fracaso:
 * un choque se explica distinto que quedarse sin bateria, y esa diferencia es la que sostiene
 * los mensajes de error del juego.</p>
 */
public enum Estado {

    /** La ejecucion todavia no termino. */
    EN_CURSO("en curso"),

    /** Se encendieron todos los faros y, si hacia falta, el farero volvio a la base. */
    EXITO("nivel completado"),

    /** El farero intento entrar en una celda que no es transitable. */
    CHOQUE("el farero choco"),

    /** La energia llego a cero antes de cumplir el objetivo. */
    SIN_ENERGIA("se quedo sin energia"),

    /** El programa termino sin cumplir el objetivo. */
    PROGRAMA_INCOMPLETO("el programa termino sin cumplir el objetivo");

    private final String descripcion;

    /**
     * Construye el estado con el texto que se muestra al jugador.
     *
     * @param descripcion frase breve que explica el estado
     */
    Estado(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * Devuelve la descripcion legible del estado.
     *
     * @return la frase que se muestra en pantalla
     */
    public String descripcion() {
        return descripcion;
    }

    /**
     * Indica si la ejecucion ya termino.
     *
     * @return {@code true} si el estado no es {@link #EN_CURSO}
     */
    public boolean termino() {
        return this != EN_CURSO;
    }

    /**
     * Indica si el estado corresponde a un nivel ganado.
     *
     * @return {@code true} solo para {@link #EXITO}
     */
    public boolean gano() {
        return this == EXITO;
    }
}
