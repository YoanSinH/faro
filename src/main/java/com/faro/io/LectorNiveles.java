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
 * Carga los niveles desde los recursos del proyecto. Los niveles son datos: agregar uno nuevo
 * es escribir un JSON y sumarlo al indice, sin tocar una linea de Java.
 */
public final class LectorNiveles {

    private static final String CARPETA = "niveles/";

    private final ObjectMapper mapper = JsonMapper.builder()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    public List<Nivel> cargarTodos() {
        List<Integer> ids = leerIndice();
        List<Nivel> niveles = new ArrayList<>(ids.size());
        for (int id : ids) {
            niveles.add(cargar(id));
        }
        return niveles;
    }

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
