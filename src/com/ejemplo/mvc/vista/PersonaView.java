package com.ejemplo.mvc.vista;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import com.ejemplo.mvc.modelo.Persona;

import java.awt.*;
import java.util.List;

public class PersonaView extends JFrame {

    public interface Listener {
        void crear(String nombre, String apellido, int edad);
        void listar();
        void buscar(Long id);
        void modificar(Long id, String nombre,
                       String apellido, int edad);
        void eliminar(Long id);
    }

    private Listener listener;

    private JTextField txtId;
    private JTextField txtNombre;
    private JTextField txtApellido;
    private JTextField txtEdad;

    private JButton btnCrear;
    private JButton btnListar;
    private JButton btnBuscar;
    private JButton btnModificar;
    private JButton btnEliminar;
    private JButton btnLimpiar;

    private JTable tabla;
    private DefaultTableModel modelo;

    public PersonaView() {

        setTitle("Gestión de Personas");
        setSize(800, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        inicializarComponentes();
        configurarEventos();
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    private void inicializarComponentes() {

        setLayout(new BorderLayout(10, 10));

        // FORMULARIO

        JPanel panelFormulario = new JPanel(
                new GridLayout(4, 2, 10, 10));

        panelFormulario.setBorder(
                BorderFactory.createTitledBorder(
                        "Datos de la persona"));

        txtId = new JTextField();
        txtNombre = new JTextField();
        txtApellido = new JTextField();
        txtEdad = new JTextField();

        // El ID se genera automáticamente.
        // txtId.setEditable(false);

        panelFormulario.add(new JLabel("ID:"));
        panelFormulario.add(txtId);

        panelFormulario.add(new JLabel("Nombre:"));
        panelFormulario.add(txtNombre);

        panelFormulario.add(new JLabel("Apellido:"));
        panelFormulario.add(txtApellido);

        panelFormulario.add(new JLabel("Edad:"));
        panelFormulario.add(txtEdad);

        // BOTONES

        JPanel panelBotones = new JPanel(
                new FlowLayout(FlowLayout.CENTER));

        btnCrear = new JButton("Crear");
        btnListar = new JButton("Listar");
        btnBuscar = new JButton("Buscar por ID");
        btnModificar = new JButton("Modificar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar");

        panelBotones.add(btnCrear);
        panelBotones.add(btnListar);
        panelBotones.add(btnBuscar);
        panelBotones.add(btnModificar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        // TABLA

        modelo = new DefaultTableModel(
                new Object[]{"ID", "Nombre",
                    "Apellido", "Edad"}, 0) {

            @Override
            public boolean isCellEditable(
                    int row, int column) {
                return false;
            }
        };

        tabla = new JTable(modelo);
        tabla.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(tabla);

        scroll.setBorder(
                BorderFactory.createTitledBorder(
                        "Listado de personas"));

        // PANEL SUPERIOR

        JPanel panelSuperior = new JPanel(
                new BorderLayout(10, 10));

        panelSuperior.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 10, 10, 10));

        panelSuperior.add(panelFormulario,
                BorderLayout.CENTER);

        panelSuperior.add(panelBotones,
                BorderLayout.SOUTH);

        add(panelSuperior, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private void configurarEventos() {

        btnCrear.addActionListener(e -> {
            try {
                validarCampos();

                if (listener != null) {
                    listener.crear(
                            txtNombre.getText().trim(),
                            txtApellido.getText().trim(),
                            Integer.parseInt(
                                    txtEdad.getText().trim())
                    );
                }

            } catch (NumberFormatException ex) {
                mostrarError("La edad debe ser un número.");
            } catch (IllegalArgumentException ex) {
                mostrarError(ex.getMessage());
            }
        });

        btnListar.addActionListener(e -> {
            if (listener != null) {
                listener.listar();
            }
        });

        btnBuscar.addActionListener(e -> {
            try {
                Long id = obtenerId();

                if (listener != null) {
                    listener.buscar(id);
                }

            } catch (NumberFormatException ex) {
                mostrarError("Ingrese un ID válido.");
            }
        });

        btnModificar.addActionListener(e -> {
            try {
                Long id = obtenerId();
                validarCampos();

                if (listener != null) {
                    listener.modificar(
                            id,
                            txtNombre.getText().trim(),
                            txtApellido.getText().trim(),
                            Integer.parseInt(
                                    txtEdad.getText().trim())
                    );
                }

            } catch (NumberFormatException ex) {
                mostrarError("Verifique el ID y la edad.");
            } catch (IllegalArgumentException ex) {
                mostrarError(ex.getMessage());
            }
        });

        btnEliminar.addActionListener(e -> {
            try {
                Long id = obtenerId();

                int respuesta = JOptionPane.showConfirmDialog(
                        this,
                        "¿Desea eliminar esta persona?",
                        "Confirmar eliminación",
                        JOptionPane.YES_NO_OPTION
                );

                if (respuesta == JOptionPane.YES_OPTION
                        && listener != null) {
                    listener.eliminar(id);
                }

            } catch (NumberFormatException ex) {
                mostrarError("Ingrese un ID válido.");
            }
        });

        btnLimpiar.addActionListener(e -> limpiar());

        // Al seleccionar una fila, cargar los datos.
        tabla.getSelectionModel()
                .addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                int fila = tabla.getSelectedRow();

                if (fila >= 0) {

                    txtId.setText(
                            modelo.getValueAt(fila, 0).toString());

                    txtNombre.setText(
                            modelo.getValueAt(fila, 1).toString());

                    txtApellido.setText(
                            modelo.getValueAt(fila, 2).toString());

                    txtEdad.setText(
                            modelo.getValueAt(fila, 3).toString());
                }
            }
        });
    }

    // MÉTODOS PARA OBTENER LOS DATOS

    private Long obtenerId() {
        return Long.parseLong(txtId.getText().trim());
    }

    private void validarCampos() {

        String nombre = txtNombre.getText().trim();
        String apellido = txtApellido.getText().trim();

        if (nombre.isEmpty() || apellido.isEmpty()) {
            throw new IllegalArgumentException(
                    "Nombre y apellido son obligatorios.");
        }

        int edad = Integer.parseInt(
                txtEdad.getText().trim());

        if (edad < 0) {
            throw new IllegalArgumentException(
                    "La edad no puede ser negativa.");
        }
    }

    // MÉTODOS PARA MOSTRAR INFORMACIÓN

    public void mostrarPersona(Persona persona) {

        if (persona == null) {
            mostrarError("No se encontró la persona.");
            return;
        }

        txtId.setText(String.valueOf(persona.getId()));
        txtNombre.setText(persona.getNombre());
        txtApellido.setText(persona.getApellido());
        txtEdad.setText(String.valueOf(persona.getEdad()));
    }

    public void mostrarListado(List<Persona> personas) {

        modelo.setRowCount(0);

        for (Persona persona : personas) {

            modelo.addRow(new Object[]{
                persona.getId(),
                persona.getNombre(),
                persona.getApellido(),
                persona.getEdad()
            });
        }
    }

    public void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    public void limpiar() {

        txtId.setText("");
        txtNombre.setText("");
        txtApellido.setText("");
        txtEdad.setText("");

        tabla.clearSelection();
        txtNombre.requestFocus();
    }

    public void mostrar() {
        setVisible(true);
    }
}
