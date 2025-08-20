package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LibroDAO {

    // 1. Ag Libro
    public void registrarLibro(Libro libro) {
        String sql = "INSERT INTO libro (titulo, autor, codigo) VALUES (?, ?, ?)";
        try (Connection conn = ConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, libro.getTitulo());
            stmt.setString(2, libro.getAutor());
            stmt.setString(3, libro.getCodigo());

            stmt.executeUpdate();
            System.out.println("Libro registrado correctamente en la BD.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 2. lista libros
    public void listarLibros() {
        String sql = "SELECT * FROM libro";
        try (Connection conn = ConnectionPool.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            boolean hayRegistros = false;
            while (rs.next()) {
                hayRegistros = true;
                int id = rs.getInt("id");
                String titulo = rs.getString("titulo");
                String autor = rs.getString("autor");
                String codigo = rs.getString("codigo");
                System.out.println(id + " - " + titulo + " - " + autor + " - " + codigo);
            }
            if (!hayRegistros) {
                System.out.println("No hay libros registrados en la BD.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

   
    // 5. Obtener lista
    public List<Libro> getLibros() {
        List<Libro> lista = new ArrayList<>();
        String sql = "SELECT * FROM libro";
        try (Connection conn = ConnectionPool.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                lista.add(new Libro(
                        rs.getString("titulo"),
                        rs.getString("autor"),
                        rs.getString("codigo")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    
}
