/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.misaldo.controller;

import com.example.misaldo.model.budget;
import com.example.misaldo.model.Salary;
import com.example.misaldo.model.User;
import com.example.utiles.FechaUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Alejandro
 */
@Repository
public class PeriodController {

    Configuration conf = new Configuration();
    FechaUtil u = new FechaUtil();

    @Autowired
    private DataSource dataSource;

    private static String fields = " p.id, p.id_usuario, u.username, p.nombre, p.fecha_inicio, p.fecha_fin, p.estado, p.id_salario, s.cantidad, p.ahorro, p.ahorrado, p.a_gastar, p.restante, p.restante_anterior ";
    private static String leftJoinType = "\n INNER JOIN usuario u ON u.id = p.id_usuario \n"
            + " LEFT JOIN salario s ON s.id = p.id_salario\n";
    private static String whereClausule = "\n WHERE p.id_usuario = ?\n";

    public List<budget> getPeriods(int idUsuario) {
        List<budget> l = new ArrayList();
        String sql = "SELECT " + fields + " FROM presupuesto p" + leftJoinType
                + whereClausule
                + "ORDER BY p.fecha_inicio DESC";

        //System.out.println("Consulta de Periodos ----> "  + sql);
        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    budget p = new budget();

                    p.setId(rs.getInt("p.id"));
                    p.setIdUsuario(new User());
                    p.getIdUsuario().setId(rs.getInt("p.id_usuario"));
                    p.getIdUsuario().setUsername(rs.getString("u.username"));
                    p.setNombre(rs.getString("p.nombre"));

                    SimpleDateFormat formato = new SimpleDateFormat("dd-MM-yyyy");

                    Date fechaInicio = rs.getDate("p.fecha_inicio");
                    Date fechaFin = rs.getDate("p.fecha_fin");

                    p.setFechaInicio(fechaInicio != null ? formato.format(fechaInicio) : null);
                    p.setFechaFin(fechaFin != null ? formato.format(fechaFin) : null);

                    p.setEstado(rs.getString("p.estado"));
                    p.setIdSalario(new Salary());
                    p.getIdSalario().setId(rs.getInt("p.id_salario"));
                    p.getIdSalario().setCantidad(rs.getFloat("s.cantidad"));
                    p.setPorcentajeAhorro(rs.getFloat("p.ahorro"));
                    p.setAhorrado(rs.getFloat("p.ahorrado"));
                    p.setaGastar(rs.getFloat("p.a_gastar"));
                    p.setRestante(rs.getFloat("p.restante"));
                    p.setRestanteAnterior(rs.getFloat("p.restante_anterior"));

                    l.add(p);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("ERROR: something fails serching periods", e);
        }

        return l;
    }

    public budget getPeriodById(int idUser, int id) {
        budget p = new budget();
        String sql = "SELECT " + fields + " FROM presupuesto p" + leftJoinType
                + whereClausule + "AND p.id = ?";

        System.out.println("Consulta de presupuesto por id ----> " + sql);
        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            ps.setInt(2, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    p.setId(rs.getInt("p.id"));
                    p.setIdUsuario(new User());
                    p.getIdUsuario().setId(rs.getInt("p.id_usuario"));
                    p.getIdUsuario().setUsername(rs.getString("u.username"));
                    p.setNombre(rs.getString("p.nombre"));

                    SimpleDateFormat formato = new SimpleDateFormat("dd-MM-yyyy");

                    Date fechaInicio = rs.getDate("p.fecha_inicio");
                    Date fechaFin = rs.getDate("p.fecha_fin");

                    p.setFechaInicio(fechaInicio != null ? formato.format(fechaInicio) : null);
                    p.setFechaFin(fechaFin != null ? formato.format(fechaFin) : null);

                    p.setEstado(rs.getString("p.estado"));
                    p.setIdSalario(new Salary());
                    p.getIdSalario().setId(rs.getInt("p.id_salario"));
                    p.getIdSalario().setCantidad(rs.getFloat("s.cantidad"));
                    p.setPorcentajeAhorro(rs.getFloat("p.ahorro"));
                    p.setAhorrado(rs.getFloat("p.ahorrado"));
                    p.setaGastar(rs.getFloat("p.a_gastar"));
                    p.setRestante(rs.getFloat("p.restante"));
                    p.setRestanteAnterior(rs.getFloat("p.restante_anterior"));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("ERROR: something fails serching budgets", e);
        }

        return p;
    }

    public float getPreviousPeriodId(int idUser, String fecha, int idPresupuesto) {

        String sql = "SELECT restante FROM presupuesto \n"
                + "WHERE id_usuario = ? AND fecha_inicio < ? AND id <> ? \n"
                + "ORDER BY fecha_inicio DESC \n"
                + "LIMIT 1";

        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            DateTimeFormatter formato = DateTimeFormatter.ISO_LOCAL_DATE;

            LocalDate fechaConvertida = LocalDate.parse(
                    fecha,
                    DateTimeFormatter.ofPattern("dd-MM-yyyy")
            );

            ps.setInt(1, idUser);
            ps.setDate(2, java.sql.Date.valueOf(fechaConvertida));
            ps.setInt(3, idPresupuesto);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getFloat("restante");
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("ERROR: searching previous budget", e);
        }

        return 0;
    }

    public int getPreviousId(int idUser, String fecha) {

        String sql = "SELECT id FROM presupuesto \n"
                + "WHERE id_usuario = ? AND fecha_inicio < ? AND fecha_fin IS NULL \n"
                + "ORDER BY fecha_inicio DESC \n"
                + "LIMIT 1";

        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            DateTimeFormatter formato = DateTimeFormatter.ISO_LOCAL_DATE;

            LocalDate fechaConvertida = LocalDate.parse(fecha, formato);

            ps.setInt(1, idUser);
            ps.setDate(2, java.sql.Date.valueOf(fechaConvertida));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("ERROR: searching previous budget", e);
        }

        return 0;
    }

    public float getProgressById(int id) {
        String sql = "Select restante from presupuesto Where id = ?";

        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getFloat("restante");
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("ERROR: searching previous budget", e);
        }

        return 0;
    }

    public boolean setPeriod(budget p) {
        boolean b = false;

        String sql = "INSERT INTO presupuesto (id, id_usuario, nombre, fecha_inicio, fecha_fin, estado, id_salario, ahorro, ahorrado, a_gastar, restante, restante_anterior)\n"
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)\n"
                + "ON DUPLICATE KEY UPDATE\n"
                + "    id_usuario = VALUES(id_usuario),\n"
                + "    nombre = VALUES(nombre),\n"
                + "    fecha_inicio = VALUES(fecha_inicio),\n"
                + "    fecha_fin = VALUES(fecha_fin),\n"
                + "    estado = VALUES(estado),\n"
                + "    id_salario = VALUES(id_salario),\n"
                + "    ahorro = VALUES(ahorro),\n"
                + "    ahorrado = VALUES(ahorrado),\n"
                + "    a_gastar = VALUES(a_gastar),\n"
                + "    restante = VALUES(restante),\n"
                + "    restante_anterior = VALUES(restante_anterior)";

        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            if (p.getId() == 0) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, p.getId());
            }

            ps.setInt(2, p.getIdUsuario().getId());
            ps.setString(3, p.getNombre());
            ps.setDate(4, u.convertirFecha(p.getFechaInicio()));
            if (p.getFechaFin() != null && !p.getFechaFin().isBlank()) {
                LocalDate fechaFin = LocalDate.parse(
                        p.getFechaFin(),
                        DateTimeFormatter.ofPattern("dd-MM-yyyy")
                );

                ps.setDate(5, java.sql.Date.valueOf(fechaFin));
            } else {
                ps.setNull(5, Types.DATE);
            }
            ps.setString(6, p.getEstado());
            ps.setInt(7, p.getIdSalario().getId());
            ps.setFloat(8, p.getPorcentajeAhorro());

            // Campos calculados
            float ahorrado = (p.getIdSalario().getCantidad() * p.getPorcentajeAhorro()) / 100;
            float aGastar = p.getIdSalario().getCantidad() - ahorrado;
            float restanteAnterior = getPreviousPeriodId(p.getIdUsuario().getId(), p.getFechaInicio(), p.getId());

            float restante = aGastar + restanteAnterior;

            if (p.getId() > 0) {
                restante += getTotalTransactions(p.getId());
            }
            ps.setFloat(9, ahorrado);
            ps.setFloat(10, aGastar);
            ps.setFloat(11, restante);
            ps.setFloat(12, restanteAnterior);

            b = ps.executeUpdate() > 0;

            if (b && p.getId() == 0) {
                int idTemp = getPreviousId(p.getIdUsuario().getId(), p.getFechaInicio());
                updatePeriodEndDate(idTemp, p.getFechaInicio());

            }

            if (b && p.getId() > 0) {
                actualizarPresupuestosPosteriores(p.getIdUsuario().getId(), p.getId());
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error guardando presupuesto", e);
        }
        return b;
    }

    public boolean updatePeriodEndDate(int id, String fecha) {
        String sql = "UPDATE presupuesto SET fecha_fin = ? WHERE id = ?";

        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            LocalDate fechaFinal = LocalDate.parse(fecha).minusDays(1);

            ps.setDate(1, java.sql.Date.valueOf(fechaFinal));
            ps.setInt(2, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error actualizando fecha final del presupuesto", e);
        }
    }

    public float getTotalTransactions(int idPresupuesto) {

        String sql = "Select t.cantidad, t.id_tipo From transaccion t\n"
                + "Inner JOIN presupuesto p On t.id_periodo = p.id\n"
                + "Where p.id = ?";

        float quantity = 0;

        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPresupuesto);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    if (rs.getInt("t.id_tipo") == 1) {
                        quantity = quantity - rs.getFloat("t.cantidad");
                    } else {
                        quantity = quantity + rs.getFloat("t.cantidad");
                    }

                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("ERROR: something fails searching total transactions", e);
        }

        return quantity;

    }

    public boolean deletePeriod(int id) {

        boolean b = false;

        String sql = "DELETE FROM presupuesto WHERE id = ?";
        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            b = ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error borrando el presupuesto", e);
        }
        return b;
    }

    public boolean changeProgress(int id, float quantity, int type) {
        boolean b = false;

        String sql = "UPDATE presupuesto set restante = ? where id = ?";
        float updateProgress = 0;
        if (type == 2) {
            updateProgress = getProgressById(id) + quantity;
            System.out.println("ESTA SUMANDO " + type + " ESTE ES EL TIPO");
        } else {
            updateProgress = getProgressById(id) - quantity;
            System.out.println("ESTA RESTANDO " + type + " ESTE ES EL TIPO");
        }

        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setFloat(1, updateProgress);
            ps.setInt(2, id);

            b = ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error guardando presupuesto", e);
        }
        return b;
    }

    public void actualizarPresupuestosPosteriores(int idUsuario, int idPresupuesto) {

        String sqlAnterior = "SELECT fecha_inicio, restante "
                + "FROM presupuesto WHERE id = ? AND id_usuario = ?";

        String sqlPosteriores = "SELECT id, a_gastar "
                + "FROM presupuesto "
                + "WHERE id_usuario = ? AND fecha_inicio > ? "
                + "ORDER BY fecha_inicio ASC";

        String sqlActualizar = "UPDATE presupuesto "
                + "SET restante_anterior = ?, restante = ? "
                + "WHERE id = ?";

        try (Connection conn = dataSource.getConnection()) {

            java.sql.Date fechaInicio;
            float restanteAnterior;

            try (PreparedStatement ps = conn.prepareStatement(sqlAnterior)) {

                ps.setInt(1, idPresupuesto);
                ps.setInt(2, idUsuario);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new RuntimeException("Presupuesto no encontrado");
                    }

                    fechaInicio = rs.getDate("fecha_inicio");
                    restanteAnterior = rs.getFloat("restante");
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlPosteriores)) {

                ps.setInt(1, idUsuario);
                ps.setDate(2, fechaInicio);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        int id = rs.getInt("id");
                        float aGastar = rs.getFloat("a_gastar");

                        float transacciones = getTotalTransactions(id);

                        float restante = aGastar + restanteAnterior + transacciones;

                        try (PreparedStatement update = conn.prepareStatement(sqlActualizar)) {

                            update.setFloat(1, restanteAnterior);
                            update.setFloat(2, restante);
                            update.setInt(3, id);

                            update.executeUpdate();
                        }

                        restanteAnterior = restante;
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error actualizando presupuestos posteriores", e);
        }
    }
}
