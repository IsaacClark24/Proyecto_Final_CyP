package org.equipo10.src.gui;

import org.equipo10.src.model.Persona;
import org.equipo10.src.repository.PersonaRepository;
import org.equipo10.src.service.PersonaService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

@Component
@Profile("!test")
public class PersonaForm extends JFrame {

    private final PersonaService personaService;
    private final PersonaRepository personaRepository;

    // Componentes del Formulario
    private JTextField txtNombre = new JTextField();
    private JTextField txtApellidos = new JTextField();
    private JFormattedTextField txtFecha;
    private JTextField txtPeso = new JTextField();
    private JTextField txtEstatura = new JTextField();
    private JComboBox<String> cbGenero = new JComboBox<>(new String[]{"Femenino", "Masculino", "Binario", "No Binario", "Sin Definición"});
    private JComboBox<String> cbEstatus = new JComboBox<>(new String[]{"Mexicano", "Ciudadano", "Nacionalizado", "Residente Temporal", "Residente Permanente"});
    private JTextField txtTelefono = new JTextField();
    private JTextField txtEmail = new JTextField();

    // Botones
    private JButton btnGuardar = new JButton("Guardar Persona");
    private JButton btnListar = new JButton("Actualizar Tabla");
    private JButton btnEliminar = new JButton("Eliminar Seleccionado");
    private JButton btnModificar = new JButton("Modificar Seleccionado");

    // Tabla y Modelo
    private JTable tabla;
    private DefaultTableModel modeloTabla;

    public PersonaForm(PersonaService personaService, PersonaRepository personaRepository) {
        this.personaService = personaService;
        this.personaRepository = personaRepository;

        try {
            javax.swing.text.MaskFormatter mascara = new javax.swing.text.MaskFormatter("##/##/####");
            mascara.setPlaceholderCharacter('_');
            this.txtFecha = new JFormattedTextField(mascara);
        } catch (java.text.ParseException e) {
            this.txtFecha = new JFormattedTextField();
        }

        configurarVentana();
        inicializarComponentes();
    }

    private void configurarVentana() {
        setTitle("Sistema de Gestión de Personas - Firestore MVC");
        setSize(1100, 650); // Tamaño ampliado para ver todas las columnas
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        setLocationRelativeTo(null);
    }

    private void inicializarComponentes() {
        // Panel Superior: Formulario
        JPanel pnlForm = new JPanel(new GridLayout(6, 4, 10, 10));
        pnlForm.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        pnlForm.add(new JLabel("Nombre:")); pnlForm.add(txtNombre);
        pnlForm.add(new JLabel("Apellidos:")); pnlForm.add(txtApellidos);
        pnlForm.add(new JLabel("Fecha (dd/mm/yyyy):")); pnlForm.add(txtFecha);
        pnlForm.add(new JLabel("Género:")); pnlForm.add(cbGenero);
        pnlForm.add(new JLabel("Estatus Migratorio:")); pnlForm.add(cbEstatus);
        pnlForm.add(new JLabel("Teléfono:")); pnlForm.add(txtTelefono);
        pnlForm.add(new JLabel("Email:")); pnlForm.add(txtEmail);
        pnlForm.add(new JLabel("Peso (kg):")); pnlForm.add(txtPeso);
        pnlForm.add(new JLabel("Estatura (m):")); pnlForm.add(txtEstatura);
        pnlForm.add(new JLabel("")); // Espacio vacío
        pnlForm.add(btnGuardar);

        // Panel Central: Tabla
        modeloTabla = new DefaultTableModel(new String[]{
                "ID", "Nombre", "Apellidos", "Fecha Nac.", "Género", "Estatus", "Teléfono", "Email", "Peso", "Est.", "IMC", "RFC", "CURP"
        }, 0);

        tabla = new JTable(modeloTabla);
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        JScrollPane scrollPane = new JScrollPane(tabla,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        // Panel Inferior: Acciones
        JPanel pnlAcciones = new JPanel();
        pnlAcciones.add(btnModificar);
        pnlAcciones.add(btnListar);
        pnlAcciones.add(btnEliminar);

        add(pnlForm, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(pnlAcciones, BorderLayout.SOUTH);

        // --- EVENTO DE SELECCIÓN DE TABLA ---
        tabla.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int fila = tabla.getSelectedRow();
                if (fila != -1) {
                    txtNombre.setText(modeloTabla.getValueAt(fila, 1).toString());
                    txtApellidos.setText(modeloTabla.getValueAt(fila, 2).toString());
                    txtFecha.setText(modeloTabla.getValueAt(fila, 3).toString());
                    cbGenero.setSelectedItem(modeloTabla.getValueAt(fila, 4).toString());
                    cbEstatus.setSelectedItem(modeloTabla.getValueAt(fila, 5).toString());
                    txtTelefono.setText(modeloTabla.getValueAt(fila, 6).toString());
                    txtEmail.setText(modeloTabla.getValueAt(fila, 7).toString());
                    txtPeso.setText(modeloTabla.getValueAt(fila, 8).toString());
                    txtEstatura.setText(modeloTabla.getValueAt(fila, 9).toString());
                }
            }
        });

        // Eventos de botones
        btnModificar.addActionListener(e -> ejecutarActualizacion());
        btnGuardar.addActionListener(e -> ejecutarGuardado());
        btnListar.addActionListener(e -> cargarDatos());
        btnEliminar.addActionListener(e -> ejecutarEliminacion());

        cargarDatos();
    }

    private void cargarDatos() {
        try {
            modeloTabla.setRowCount(0); // LIMPIEZA PARA EVITAR REPETIDOS
            List<Persona> personas = personaRepository.obtenerTodas();

            for (Persona p : personas) {
                modeloTabla.addRow(new Object[]{
                        p.getId(), p.getNombre(), p.getApellidos(), p.getFechaDeNacimiento(),
                        p.getGenero(), p.getEstatusMigratorio(), p.getTelefono(), p.getEmail(),
                        p.getPeso(), p.getEstatura(),
                        p.getImc() != null ? String.format("%.2f", p.getImc()) : "",
                        p.getRfc(), p.getCurp()
                });
            }
        } catch (Exception e) {
            System.err.println("Error al cargar tabla: " + e.getMessage());
        }
    }

    private void ejecutarGuardado() {
        try {
            Persona p = new Persona();
            p.setNombre(txtNombre.getText());
            p.setApellidos(txtApellidos.getText());
            String fechaInput = txtFecha.getText();
            if (fechaInput.contains("_")) {
                throw new RuntimeException("La fecha está incompleta.");
            }
            p.setFechaDeNacimiento(fechaInput);
            p.setGenero(cbGenero.getSelectedItem().toString());
            p.setEstatusMigratorio(cbEstatus.getSelectedItem().toString());
            p.setTelefono(txtTelefono.getText());
            p.setEmail(txtEmail.getText());
            p.setPeso(Double.parseDouble(txtPeso.getText()));
            p.setEstatura(Double.parseDouble(txtEstatura.getText()));

            // Procesar cálculos y guardar
            personaService.procesarPersona(p);
            personaRepository.guardarPersona(p);

            JOptionPane.showMessageDialog(this, "¡Persona guardada con éxito!");
            limpiarCampos();
            cargarDatos();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error en los datos: " + ex.getMessage());
        }
    }

    private void ejecutarEliminacion() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona una fila primero.");
            return;
        }

        Object idObj = modeloTabla.getValueAt(fila, 0);
        if (idObj == null) return;

        try {
            personaRepository.eliminarPersona(idObj.toString());
            JOptionPane.showMessageDialog(this, "Registro eliminado.");
            cargarDatos();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudo eliminar.");
        }
    }

    private void ejecutarActualizacion() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona a alguien de la tabla para editar.");
            return;
        }

        try {
            Persona p = new Persona();
            p.setId(modeloTabla.getValueAt(fila, 0).toString()); // Tomamos el ID de la tabla
            p.setNombre(txtNombre.getText());
            p.setApellidos(txtApellidos.getText());
            p.setFechaDeNacimiento(txtFecha.getText());
            p.setGenero(cbGenero.getSelectedItem().toString());
            p.setEstatusMigratorio(cbEstatus.getSelectedItem().toString());
            p.setTelefono(txtTelefono.getText());
            p.setEmail(txtEmail.getText());
            p.setPeso(Double.parseDouble(txtPeso.getText()));
            p.setEstatura(Double.parseDouble(txtEstatura.getText()));

            personaService.procesarPersona(p);
            personaRepository.actualizarPersona(p);

            JOptionPane.showMessageDialog(this, "Datos actualizados correctamente.");
            cargarDatos();
            limpiarCampos();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al actualizar: " + ex.getMessage());
        }
    }

    private void limpiarCampos() {
        txtNombre.setText(""); txtApellidos.setText(""); txtFecha.setValue(null);
        txtTelefono.setText(""); txtEmail.setText(""); txtPeso.setText(""); txtEstatura.setText("");
        cbGenero.setSelectedIndex(0); cbEstatus.setSelectedIndex(0);
    }
}
