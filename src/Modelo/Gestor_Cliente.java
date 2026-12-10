/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;
import DAOs.ClienteDAO;
import Modelo.Cliente;
import java.sql.SQLException;
import java.util.List;

public class Gestor_Cliente {
private final ClienteDAO clienteDAO;

    public Gestor_Cliente() {
        this.clienteDAO = new ClienteDAO();
    }

    public String registrarCliente(Cliente cliente) {
        try {
            String error = validarCliente(cliente, null);
            if (error != null) {
                return error;
            }

            boolean insertado = clienteDAO.registrar(cliente);
            if (insertado) {
                return "Cliente registrado correctamente.";
            }
            return "No se pudo registrar el cliente.";
        } catch (SQLException e) {
            return "Error de base de datos al registrar cliente: " + e.getMessage();
        }
    }

    public List<Cliente> consultarClientes(String filtro) throws SQLException {
        return clienteDAO.consultar(filtro);
    }

    public String modificarCliente(Cliente cliente) {
        try {
            if (cliente == null || cliente.getId() <= 0) {
                return "Seleccione un cliente válido para modificar.";
            }

            String error = validarCliente(cliente, cliente.getId());
            if (error != null) {
                return error;
            }

            boolean actualizado = clienteDAO.modificar(cliente);
            if (actualizado) {
                return "Cliente actualizado correctamente.";
            }
            return "No se encontró el cliente para actualizar.";
        } catch (SQLException e) {
            return "Error de base de datos al modificar cliente: " + e.getMessage();
        }
    }

    public String eliminarCliente(int idCliente) {
        try {
            if (idCliente <= 0) {
                return "Seleccione un cliente válido para eliminar.";
            }

            if (clienteDAO.tieneCuentasAsociadas(idCliente)) {
                return "No se puede eliminar el cliente porque tiene cuentas asociadas.";
            }

            boolean eliminado = clienteDAO.eliminar(idCliente);
            if (eliminado) {
                return "Cliente eliminado correctamente.";
            }
            return "No se encontró el cliente para eliminar.";
        } catch (SQLException e) {
            return "Error de base de datos al eliminar cliente: " + e.getMessage();
        }
    }

    private String validarCliente(Cliente cliente, Integer excluirId) throws SQLException {
        if (cliente == null) {
            return "Los datos del cliente no pueden ser nulos.";
        }

        if (cliente.getCedula() <= 0) {
            return "La identificación debe ser un número mayor que cero.";
        }

        if (clienteDAO.existeIdentificacion(cliente.getCedula(), excluirId)) {
            return "Ya existe un cliente registrado con esa identificación.";
        }

        String nombre = cliente.getName() != null ? cliente.getName().trim() : "";
        if (nombre.isEmpty()) {
            return "El nombre del cliente es obligatorio.";
        }

        String telefono = cliente.getPhone() != null ? cliente.getPhone().trim() : "";
        if (telefono.isEmpty()) {
            return "El teléfono del cliente es obligatorio.";
        }

        String correo = cliente.getGmail() != null ? cliente.getGmail().trim() : "";
        if (correo.isEmpty() || !correo.contains("@") || !correo.contains(".")) {
            return "Ingrese un correo electrónico válido.";
        }

        return null;
    }
}
