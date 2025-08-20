package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class PrestamoDAO {
    private Connection conn;

    public PrestamoDAO(Connection conn) {
        this.conn = conn;
    }

    public void realizarPrestamo() {
        Scanner sc = new Scanner(System.in);
        try {
            System.out.print("Ingrese ID del libro: ");
            int idLibro = sc.nextInt();
            System.out.print("Ingrese ID del usuario: ");
            int idUsuario = sc.nextInt();

            //Verificar si el libro está disponible
            String checkSql = "SELECT disponible FROM libro WHERE id = ?";
            PreparedStatement checkPst = conn.prepareStatement(checkSql);
            checkPst.setInt(1, idLibro);
            ResultSet rs = checkPst.executeQuery();
            if (rs.next()) {
                boolean disponible = rs.getBoolean("disponible");
                if (!disponible) {
                    System.out.println("El libro no está disponible para préstamo.");
                    rs.close();
                    checkPst.close();
                    return; 
                }
            } else {
                System.out.println("No se encontró el libro con ese ID.");
                rs.close();
                checkPst.close();
                return;
            }
            rs.close();
            checkPst.close();


            String sql = "INSERT INTO prestamo (id_libro, id_usuario, fecha_prestamo, fecha_devolucion) " +
                    "VALUES (?, ?, NOW(), DATE_ADD(NOW(), INTERVAL 15 DAY))";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, idLibro);
            pst.setInt(2, idUsuario);
            int filas = pst.executeUpdate();
            pst.close();

            if (filas > 0) {
                //Actualizar libro como no disponible
                String updateLibro = "UPDATE libro SET disponible = FALSE WHERE id = ?";
                PreparedStatement updatePst = conn.prepareStatement(updateLibro);
                updatePst.setInt(1, idLibro);
                updatePst.executeUpdate();
                updatePst.close();

                System.out.println("Préstamo registrado correctamente y libro marcado como no disponible.");
            } else {
                System.out.println("Error al registrar el préstamo.");
            }

        } catch (SQLException e) {
            System.out.println("Error SQL: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void devolverLibro() {
        Scanner sc = new Scanner(System.in);
        try {
            System.out.print("Ingrese ID del libro a devolver: ");
            int idLibro = sc.nextInt();

            
            String checkSql = "SELECT id FROM prestamo WHERE id_libro = ? AND NOW() <= fecha_devolucion";
            PreparedStatement checkPst = conn.prepareStatement(checkSql);
            checkPst.setInt(1, idLibro);
            ResultSet rs = checkPst.executeQuery();

            if (rs.next()) {
                int idPrestamo = rs.getInt("id");
                rs.close();
                checkPst.close();

                
                String updatePrestamo = "UPDATE prestamo SET fecha_devolucion = NOW() WHERE id = ?";
                PreparedStatement updatePst = conn.prepareStatement(updatePrestamo);
                updatePst.setInt(1, idPrestamo);
                updatePst.executeUpdate();
                updatePst.close();

                
                String updateLibro = "UPDATE libro SET disponible = TRUE WHERE id = ?";
                PreparedStatement updateLibroPst = conn.prepareStatement(updateLibro);
                updateLibroPst.setInt(1, idLibro);
                updateLibroPst.executeUpdate();
                updateLibroPst.close();

                System.out.println("Libro devuelto correctamente.");
            } else {
                System.out.println("No hay un préstamo activo para ese libro.");
            }

        } catch (SQLException e) {
            System.out.println("Error SQL: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void calcularMulta() {
    Scanner sc = new Scanner(System.in);
    try {
        System.out.print("Ingrese ID del libro para calcular multa: ");
        int idLibro = sc.nextInt();


        String sql = "SELECT fecha_devolucion FROM prestamo WHERE id_libro = ? ORDER BY fecha_prestamo DESC LIMIT 1";
        PreparedStatement pst = conn.prepareStatement(sql);
        pst.setInt(1, idLibro);
        ResultSet rs = pst.executeQuery();

        if (rs.next()) {
            java.sql.Date fechaLimite = rs.getDate("fecha_devolucion");
            java.sql.Date fechaActual = new java.sql.Date(System.currentTimeMillis());

            long diferencia = fechaActual.getTime() - fechaLimite.getTime();
            long diasRetraso = diferencia / (1000 * 60 * 60 * 24);

            if (diasRetraso > 0) {
                long multa = diasRetraso * 500;
                System.out.println("El libro tiene " + diasRetraso + " días de retraso.");
                System.out.println("Multa a pagar: $" + multa);
            } else {
                System.out.println("El libro fue devuelto a tiempo o aún no han pasado los 10 dias de prestamo, no hay multa.");
            }

        } else {
            System.out.println("No se encontró préstamo para ese libro.");
        }

        rs.close();
        pst.close();

    } catch (SQLException e) {
        System.out.println("Error SQL: " + e.getMessage());
    } catch (Exception e) {
        System.out.println("Error: " + e.getMessage());
    }
}

public void historialPrestamos() {
    try {
        String sql = "SELECT p.id, l.titulo, u.nombre, p.fecha_prestamo, p.fecha_devolucion " +
                     "FROM prestamo p " +
                     "JOIN libro l ON p.id_libro = l.id " +
                     "JOIN usuario u ON p.id_usuario = u.id " +
                     "ORDER BY p.fecha_prestamo DESC";

        PreparedStatement pst = conn.prepareStatement(sql);
        ResultSet rs = pst.executeQuery();

        System.out.println("----- HISTORIAL DE PRÉSTAMOS -----");
        while (rs.next()) {
            int idPrestamo = rs.getInt("id");
            String titulo = rs.getString("titulo");
            String nombreUsuario = rs.getString("nombre");
            java.sql.Date fechaPrestamo = rs.getDate("fecha_prestamo");
            java.sql.Date fechaDevolucion = rs.getDate("fecha_devolucion");

            String estado = (fechaDevolucion == null) ? "Activo" : "Devuelto";

            System.out.println("ID Préstamo: " + idPrestamo);
            System.out.println("Libro: " + titulo);
            System.out.println("Usuario: " + nombreUsuario);
            System.out.println("Fecha Préstamo: " + fechaPrestamo);
            System.out.println("Fecha Devolución: " + (fechaDevolucion != null ? fechaDevolucion : "Pendiente"));
            System.out.println("Estado: " + estado);
            System.out.println("-----------------------------------");
        }

        rs.close();
        pst.close();

    } catch (SQLException e) {
        System.out.println("Error SQL: " + e.getMessage());
    } catch (Exception e) {
        System.out.println("Error: " + e.getMessage());
    }
}

}
