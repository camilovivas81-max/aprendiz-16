package com.example.Laboratorio.Service;

import com.example.Laboratorio.Entity.Persona;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PersonaService {

    private final List<Persona> personas = new ArrayList<>();

    public PersonaService() {
        personas.add(new Persona("111", "Cristian David Henao", "345345", 33, "Ingeniero", "111", 1));
    }

    public List<Persona> listarTodas() {
        return personas;
    }

    public Optional<Persona> buscarPorDocumento(String documento) {
        return personas.stream()
                .filter(p -> p.getDocumento().equalsIgnoreCase(documento))
                .findFirst();
    }

    public Optional<Persona> buscarPorDocumentoYProfesion(String documento, String profesion) {
        return personas.stream()
                .filter(p -> p.getDocumento().equalsIgnoreCase(documento)
                        && p.getProfesion() != null
                        && p.getProfesion().equalsIgnoreCase(profesion))
                .findFirst();
    }

    public Persona guardar(Persona persona) {
        if (persona.getDocumento() == null || persona.getDocumento().isBlank()) {
            throw new IllegalArgumentException("El documento es obligatorio.");
        }
        buscarPorDocumento(persona.getDocumento()).ifPresent(existente -> {
            throw new IllegalArgumentException("Ya existe una persona con el documento: " + persona.getDocumento());
        });
        personas.add(persona);
        return persona;
    }

    public Optional<Persona> actualizar(Persona personaActualizada) {
        for (int i = 0; i < personas.size(); i++) {
            if (personas.get(i).getDocumento().equalsIgnoreCase(personaActualizada.getDocumento())) {
                personas.set(i, personaActualizada);
                return Optional.of(personaActualizada);
            }
        }
        return Optional.empty();
    }

    public boolean eliminar(String documento) {
        return personas.removeIf(p -> p.getDocumento().equalsIgnoreCase(documento));
    }
}