import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;

import model.ConnectionPool;
import model.Libro;
import model.LibroDAO;
import model.PrestamoDAO;
import model.Usuario;
import model.UsuarioDAO;

public class App {
    public static void main(String[] args) throws Exception {
        UsuarioDAO model = new UsuarioDAO();
        LibroDAO libroDAO = new LibroDAO();
        PrestamoDAO prestamoDAO = new PrestamoDAO(ConnectionPool.getInstance().getConnection());

        int menu = Integer.parseInt(JOptionPane.showInputDialog(
                "BIBLIOTECA \n" +
                        "1. Insertar Usuario\n" +
                        "2. Listar Usuarios\n" +
                        "3. Modificar Nombre Usuarios\n" +
                        "4. Eliminar Información Usuarios\n" +
                        "5. Crear Libro\n" +
                        "6. Visualizar Todos los Libros\n" +
                        "7. Realizar Prestamo\n" +
                        "8. Devolución de Libro\n" +
                        "9. Consultar multa por retraso\n" +
                        "10. Historial Prestamos\n" +
                        "11. Salir"));

        switch (menu) {
            case 1: // INSERT
                Usuario usuario = new Usuario();
                usuario.setNombre(JOptionPane.showInputDialog("Ingrese nombre:"));

                if (model.addUsuario(usuario)) {
                    System.out.println("Usuario Guardado");
                } else {
                    System.out.println("No se guardó");
                }
                break;

            case 2: // SELECT
                ArrayList<Usuario> list = model.selectUsuarios();
                for (Usuario u : list) {
                    System.out.println(u.getIdUsuario() + " - " + u.getNombre());
                }
                break;

            case 3:
                usuario = new Usuario();

                String nuevoNombre = JOptionPane.showInputDialog("Ingrese el nuevo nombre:");
                usuario.setNombre(nuevoNombre);

                if (model.updateUsuario(usuario)) {
                    System.out.println("Su nombre se ha modificado correctamente");
                } else {
                    System.out.println("No se pudo modificar la información");
                }
                break;
            case 4:
                int confirm = JOptionPane.showConfirmDialog(null, "¿Está seguro de realizar este proceso?");
                if (confirm == JOptionPane.YES_OPTION) {
                    String nombre = JOptionPane.showInputDialog("Ingrese el nombre del usuario a eliminar:");
                    if (model.deleteUsuario(nombre)) {
                        System.out.println("El usuario fue eliminado correctamente");
                    } else {
                        System.out.println("No se encontró el usuario con ese nombre");
                    }
                }
                break;
            case 5:
                String titulo = JOptionPane.showInputDialog("Ingrese el título del libro:");
                String autor = JOptionPane.showInputDialog("Ingrese el autor del libro:");
                String codigo = JOptionPane.showInputDialog("Ingrese el código del libro:");

                Libro libro = new Libro(titulo, autor, codigo);
                libroDAO.registrarLibro(libro);
                break;

            case 6:
                List<Libro> listaLibros = libroDAO.getLibros();
                if (listaLibros.isEmpty()) {
                    System.out.println("No hay libros registrados.");
                } else {
                    System.out.println("\n=== LISTADO DE LIBROS ===");
                    for (Libro l : listaLibros) {
                        System.out.println("Título: " + l.getTitulo() +
                                " | Autor: " + l.getAutor() +
                                " | Código: " + l.getCodigo());
                    }
                    System.out.println("=========================");
                }
                break;

            case 7:
                prestamoDAO.realizarPrestamo();
                break;

            case 8:
                try {
                    prestamoDAO = new PrestamoDAO(ConnectionPool.getInstance().getConnection());
                    prestamoDAO.devolverLibro();
                } catch (SQLException e) {
                    System.out.println("Error al obtener conexión: " + e.getMessage());
                }
                break;

            case 9:
                try {
                    prestamoDAO = new PrestamoDAO(ConnectionPool.getInstance().getConnection());
                    prestamoDAO.calcularMulta();
                } catch (SQLException e) {
                    System.out.println("Error al obtener conexión: " + e.getMessage());
                }
                break;

            case 10:
                try {
                    prestamoDAO = new PrestamoDAO(ConnectionPool.getInstance().getConnection());
                    prestamoDAO.historialPrestamos();
                } catch (SQLException e) {
                    System.out.println("Error al obtener conexión: " + e.getMessage());
                }
                break;
            case 11:
                System.out.println("Saliendo del programa. ¡Hasta luego!");
                break;
            default:
                System.out.println("Opción inválida");
        }
    }
}
