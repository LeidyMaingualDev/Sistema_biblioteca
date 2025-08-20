package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class UsuarioDAO {
    private PreparedStatement pst;
    private ResultSet rs;


    public boolean addUsuario(Usuario usuario) {
        boolean state = false;
        Connection connect = null;

        try {
            connect = ConnectionPool.getInstance().getConnection();

            String sql = "INSERT INTO Usuario (nombre) VALUES (?)";
            pst = connect.prepareStatement(sql);
            pst.setString(1, usuario.getNombre());

            int res = pst.executeUpdate();
            state = res > 0;

        } catch (Exception ex) {
            System.out.println("Error en addUsuario: " + ex.getMessage());
        } finally {
            try {
                ConnectionPool.getInstance().closeConnection(connect);
            } catch (Exception e) {
                System.out.println("Error cerrando conexión: " + e.getMessage());
            }
        }
        return state;
    }

    public ArrayList<Usuario> selectUsuarios() {
        ArrayList<Usuario> list = new ArrayList<>();
        Connection connect = null;

        try {
            connect = ConnectionPool.getInstance().getConnection();

            String sql = "SELECT * FROM Usuario";
            pst = connect.prepareStatement(sql);
            rs = pst.executeQuery();

            while (rs.next()) {
                Usuario usuario = new Usuario();
                usuario.setIdUsuario(rs.getInt("idUsuario"));
                usuario.setNombre(rs.getString("nombre"));
                list.add(usuario);
            }

        } catch (Exception ex) {
            System.out.println("Error en selectUsuarios: " + ex.getMessage());
        } finally {
            try {
                ConnectionPool.getInstance().closeConnection(connect);
            } catch (Exception e) {
                System.out.println("Error cerrando conexión: " + e.getMessage());
            }
        }
        return list;
    }

    public boolean updateUsuario(Usuario usuario) {
        boolean state = false;
        Connection connect = null;

        try {
            connect = ConnectionPool.getInstance().getConnection();

            if (connect != null) {
                String sql = "UPDATE Usuario SET nombre=? WHERE idUsuario=?";
                pst = connect.prepareStatement(sql);
                pst.setString(1, usuario.getNombre());
                pst.setInt(2, usuario.getIdUsuario());

                int res = pst.executeUpdate();
                state = res > 0;
            } else {
                System.out.println("Conexión fallida");
            }
        } catch (Exception ex) {
            System.out.println("Error en updateUsuario: " + ex.getMessage());
        } finally {
            try {
                ConnectionPool.getInstance().closeConnection(connect);
            } catch (Exception e) {
                System.out.println("Error cerrando conexión: " + e.getMessage());
            }
        }
        return state;
    }

    public boolean deleteUsuario(String nombre) {
        boolean state = false;
        Connection connect = null;

        try {
            connect = ConnectionPool.getInstance().getConnection();

            if (connect != null) {
                String sql = "DELETE FROM usuario WHERE nombre=?";

                pst = connect.prepareStatement(sql);
                pst.setString(1, nombre);

                int res = pst.executeUpdate();
                state = res > 0;
            } else {
                System.out.println("Conexión fallida");
            }
        } catch (Exception ex) {
            System.out.println("Error al eliminar usuario: " + ex.getMessage());
        } finally {
            try {
                ConnectionPool.getInstance().closeConnection(connect);
            } catch (Exception e) {
                System.out.println("Error al cerrar conexión: " + e.getMessage());
            }
        }
        return state;
    }

}
