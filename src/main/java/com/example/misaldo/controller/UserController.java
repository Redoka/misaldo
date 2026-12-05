package com.example.misaldo.controller;

import com.example.misaldo.model.Salary;
import org.springframework.stereotype.Repository;

import com.example.misaldo.model.User;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@Repository
public class UserController {

    private final DataSource dataSource;

    public UserController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public User findByUsername(String username) {

        String sql = "SELECT u.id, u.username, u.password, u.email, u.porcentaje_por_defecto, s.id, s.descripcion, s.cantidad FROM usuario u \n"
                + "Left Join salario s ON s.id = u.id_salario \n"
                + "WHERE u.username = ?";

        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("u.id"));
                user.setUsername(rs.getString("u.username"));
                user.setPassword(rs.getString("u.password"));
                user.setEmail(rs.getString("u.email"));
                user.setDefaultPercent(rs.getFloat("u.porcentaje_por_defecto"));

                user.setIdSalario(new Salary());
                user.getIdSalario().setId(rs.getInt("s.id"));
                user.getIdSalario().setDescripcion(rs.getString("s.descripcion"));
                user.getIdSalario().setCantidad(rs.getInt("s.cantidad"));
                return user;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public User login(User user) {
        String sql = "SELECT u.id, u.username, u.password, u.email, u.porcentaje_por_defecto, s.id, s.descripcion, s.cantidad FROM usuario u \n"
                + "Left Join salario s ON s.id = u.id_salario \n"
                + " WHERE u.username = ? and u.password = ?";

        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                User u = new User();
                u.setId(rs.getInt("u.id"));
                u.setUsername(rs.getString("u.username"));
                u.setPassword(rs.getString("u.password"));
                u.setEmail(rs.getString("u.email"));
                u.setDefaultPercent(rs.getFloat("u.porcentaje_por_defecto"));

                u.setIdSalario(new Salary());
                u.getIdSalario().setId(rs.getInt("s.id"));
                u.getIdSalario().setDescripcion(rs.getString("s.descripcion"));
                u.getIdSalario().setCantidad(rs.getInt("s.cantidad"));
                return u;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public User getUserById(int id) {
        String sql = "SELECT u.id, u.username, u.password, u.email, u.porcentaje_por_defecto, s.id, s.descripcion, s.cantidad FROM usuario u \n"
                + "Left Join salario s ON s.id = u.id_salario \n"
                + "WHERE u.id = ?";

        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("u.id"));
                user.setUsername(rs.getString("u.username"));
                user.setPassword(rs.getString("u.password"));
                user.setEmail(rs.getString("u.email"));
                user.setDefaultPercent(rs.getFloat("u.porcentaje_por_defecto"));

                user.setIdSalario(new Salary());
                user.getIdSalario().setId(rs.getInt("s.id"));
                user.getIdSalario().setDescripcion(rs.getString("s.descripcion"));
                user.getIdSalario().setCantidad(rs.getFloat("s.cantidad"));
                return user;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean register(User user) {

        String sql = "INSERT INTO usuario (username, password, email) VALUES (?, ?, ?)";

        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getEmail());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateUser(User user) {

        String sql = "UPDATE usuario SET username = ?, email = ?, porcentaje_por_defecto = ?, id_salario = ? WHERE id = ?";

        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setFloat(3, user.getDefaultPercent());

            if (user.getIdSalario() != null && user.getIdSalario().getId() > 0) {
                ps.setInt(4, user.getIdSalario().getId());
            } else {
                ps.setNull(4, java.sql.Types.INTEGER);
            }

            ps.setInt(5, user.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updatePassword(int id, String currentPassword, String newPassword) {

        String sql = "UPDATE usuario SET password = ? WHERE id = ? AND password = ?";

        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newPassword);
            ps.setInt(2, id);
            ps.setString(3, currentPassword);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteUser(int id) {
        boolean b = false;

        String sql = "DELETE FROM usuario WHERE id = ?";
        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            b = ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error borrando usuario", e);
        }
        return b;
    }
}
