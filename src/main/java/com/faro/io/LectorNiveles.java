package com.faro.io;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.faro.modelo.Nivel;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Carga los niveles desde los recursos del proyecto.
 *
 * <p>Los niveles son datos: agregar uno nuevo es escribir un JSON y sumarlo al indice, sin
 * tocar una linea de Java ni recompilar. El lector solo conoce el formato y las validaciones,
 * no las reglas del juego.</p>
 */
public final class LectorNiveles {

    private static final String CARPETA = "niveles/";

    /**
     * Crea un lector con su propio mapeador de JSON.
     *
     * <p>Se desactiva el fallo por propiedades desconocidas para que un campo nuevo en el
     * archivo, como la descripcion, no rompa la carga en versiones anteriores.</p>
     */
    public LectorNiveles() {
    }

    private final ObjectMapper mapper = JsonMapper.builder()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    /**
     * Carga todos los niveles declarados en el indice, en orden.
     *
     * @return lista de niveles lista para jugar
     * @throws NivelInvalidoException si falta el indice o alguno de los niveles no es valido
     */
    public List<Nivel> cargarTodos() {
        List<Integer> ids = leerIndice();
        List<Nivel> niveles = new ArrayList<>(ids.size());
        for (int id : ids) {
            niveles.add(cargar(id));
        }
        return niveles;
    }

    /**
     * Carga un nivel por su numero.
     *
     * @param id numero de nivel
     * @return el nivel cargado
     * @throws NivelInvalidoException si el recurso no existe, no se puede leer o no es valido
     */
    public Nivel cargar(int id) {
        String recurso = CARPETA + "nivel-%02d.json".formatted(id);
        try (InputStream entrada = LectorNiveles.class.getClassLoader().getResourceAsStream(recurso)) {
            if (entrada == null) {
                throw new NivelInvalidoException("No existe el recurso " + recurso);
            }
            NivelDto dto = mapper.readValue(entrada, NivelDto.class);
            return dto.aNivel();
        } catch (IOException e) {
            throw new NivelInvalidoException("No se pudo leer " + recurso, e);
        } catch (IllegalArgumentException e) {
            throw new NivelInvalidoException("Nivel invalido en " + recurso + ": " + e.getMessage(), e);
        }
    }

    /**
     * Lee el indice que indica que niveles existen y en que orden.
     *
     * @return los numeros de nivel declarados
     * @throws NivelInvalidoException si el indice falta o no se puede leer
     */
    private List<Integer> leerIndice() {
        String recurso = CARPETA + "indice.json";
        try (InputStream entrada = LectorNiveles.class.getClassLoader().getResourceAsStream(recurso)) {
            if (entrada == null) {
                throw new NivelInvalidoException("Falta el indice de niveles: " + recurso);
            }
            return mapper.readValue(entrada, mapper.getTypeFactory()
                    .constructCollectionType(List.class, Integer.class));
        } catch (IOException e) {
            throw new NivelInvalidoException("No se pudo leer " + recurso, e);
        }
    }
}
