package com.faro.motor;

/** Como termino (o como va) una ejecucion. */
public enum Estado {

    EN_CURSO("en curso"),
    EXITO("nivel completado"),
    CHOQUE("el farero choco"),
    SIN_ENERGIA("se quedo sin energia"),
    PROGRAMA_INCOMPLETO("el programa termino sin cumplir el objetivo");

    private final String descripcion;

    Estado(String descripcion) {
        this.descripcion = descripcion;
    }

    public String descripcion() {
        return descripcion;
    }

    public boolean termino() {
        return this != EN_CURSO;
    }

    public boolean gano() {
        return this == EXITO;
    }
}
