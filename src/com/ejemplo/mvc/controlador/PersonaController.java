package com.ejemplo.mvc.controlador;


import java.util.List;

import com.ejemplo.mvc.modelo.Persona;
import com.ejemplo.mvc.modelo.PersonaService;
import com.ejemplo.mvc.vista.PersonaView;

public class PersonaController {

    private final PersonaService servicio;
    private final PersonaView vista;

    public PersonaController(
            PersonaService servicio,
            PersonaView vista) {

        this.servicio = servicio;
        this.vista = vista;

        configurarEventos();
    }

    public void iniciar() {
        vista.mostrar();
        listarPersonas();
    }

    private void configurarEventos() {

        vista.setListener(new PersonaView.Listener() {

            @Override
            public void crear(String nombre,
                              String apellido, int edad) {
                crearPersona(nombre, apellido, edad);
            }

            @Override
            public void listar() {
                listarPersonas();
            }

            @Override
            public void buscar(Long id) {
                buscarPersona(id);
            }

            @Override
            public void modificar(Long id, String nombre,
                                  String apellido, int edad) {
                modificarPersona(id, nombre, apellido, edad);
            }

            @Override
            public void eliminar(Long id) {
                eliminarPersona(id);
            }
        });
    }

    private void crearPersona(String nombre,
                              String apellido, int edad) {
        try {
            Persona persona =
                    servicio.crear(nombre, apellido, edad);

            vista.mostrarMensaje(
                    "Persona creada: " + persona);

            vista.limpiar();
            listarPersonas();

        } catch (Exception e) {
            vista.mostrarError(e.getMessage());
        }
    }

    private void listarPersonas() {
        try {
            List<Persona> personas = servicio.listar();
            vista.mostrarListado(personas);

        } catch (Exception e) {
            vista.mostrarError(e.getMessage());
        }
    }

    private void buscarPersona(Long id) {
        try {
            Persona persona = servicio.buscar(id);

            if (persona == null) {
                vista.mostrarError(
                        "No se encontró la persona.");
            } else {
                vista.mostrarPersona(persona);
            }

        } catch (Exception e) {
            vista.mostrarError(e.getMessage());
        }
    }

    private void modificarPersona(Long id,
                                  String nombre,
                                  String apellido,
                                  int edad) {
        try {
            Persona persona = servicio.actualizar(
                    id, nombre, apellido, edad);

            vista.mostrarMensaje(
                    "Persona actualizada: " + persona);

            vista.limpiar();
            listarPersonas();

        } catch (Exception e) {
            vista.mostrarError(e.getMessage());
        }
    }

    private void eliminarPersona(Long id) {
        try {
            if (servicio.eliminar(id)) {

                vista.mostrarMensaje(
                        "Persona eliminada con éxito.");

                vista.limpiar();
                listarPersonas();

            } else {
                vista.mostrarError(
                        "La persona no pudo ser eliminada.");
            }

        } catch (Exception e) {
            vista.mostrarError(e.getMessage());
        }
    }
}

