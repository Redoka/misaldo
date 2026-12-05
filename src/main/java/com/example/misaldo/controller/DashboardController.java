package com.example.misaldo.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;

@Repository
public class DashboardController {

    private final DataSource dataSource;

    public DashboardController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public double getAhorroAcumulado(int idUsuario) {

        String sql = "SELECT COALESCE(SUM(ahorrado), 0) AS ahorro_acumulado\n"
                + "FROM presupuesto\n"
                + "WHERE id_usuario = ?";

        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getDouble("ahorro_acumulado");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public Map<String, Object> getPresupuestoActivo(int idUsuario) {

        Map<String, Object> presupuesto = null;

        String sql = "SELECT p.id, p.nombre, p.fecha_inicio, p.fecha_fin, p.ahorro, p.ahorrado, p.a_gastar, p.restante, s.cantidad AS salario,\n"
                + "COALESCE(SUM(\n"
                + "CASE\n"
                + "WHEN t.id_tipo = 1 THEN t.cantidad\n"
                + "ELSE 0\n"
                + "END ), 0) AS gastos_realizados\n"
                + "FROM presupuesto p\n"
                + "LEFT JOIN salario s ON s.id = p.id_salario\n"
                + "LEFT JOIN transaccion t ON t.id_periodo = p.id\n"
                + "WHERE p.id_usuario = ? AND p.fecha_fin IS NULL\n"
                + "GROUP BY p.id, p.nombre, p.fecha_inicio, p.fecha_fin, p.ahorro, p.ahorrado, p.a_gastar, p.restante, s.cantidad\n"
                + "ORDER BY p.fecha_inicio DESC\n"
                + "LIMIT 1";;

        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    presupuesto = new HashMap<>();

                    presupuesto.put("id", rs.getInt("id"));
                    presupuesto.put("nombre", rs.getString("nombre"));
                    presupuesto.put("fechaInicio", rs.getString("fecha_inicio"));
                    presupuesto.put("fechaFin", rs.getString("fecha_fin"));
                    presupuesto.put("porcentajeAhorro", rs.getDouble("ahorro"));
                    presupuesto.put("ahorrado", rs.getDouble("ahorrado"));
                    presupuesto.put("aGastar", rs.getDouble("a_gastar"));
                    presupuesto.put("restante", rs.getDouble("restante"));
                    presupuesto.put("salario", rs.getDouble("salario"));
                    presupuesto.put("gastosRealizados", rs.getDouble("gastos_realizados"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return presupuesto;
    }

    public List<Map<String, Object>> getUltimosMovimientos(int idUsuario) {

        List<Map<String, Object>> movimientos = new ArrayList<>();

        String sql = "SELECT t.id, t.descripcion, t.cantidad, t.id_tipo, t.fecha, c.nombre AS categoria\n"
                + "FROM transaccion t\n"
                + "INNER JOIN presupuesto p ON p.id = t.id_periodo\n"
                + "LEFT JOIN categoria c ON c.id = t.id_categoria\n"
                + "WHERE p.id_usuario = ?\n"
                + "ORDER BY t.fecha DESC, t.id DESC\n"
                + "LIMIT 5";

        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Map<String, Object> movimiento = new HashMap<>();

                    movimiento.put("id", rs.getInt("id"));
                    movimiento.put("descripcion", rs.getString("descripcion"));
                    movimiento.put("cantidad", rs.getDouble("cantidad"));
                    movimiento.put("tipo", rs.getInt("id_tipo"));
                    movimiento.put("fecha", rs.getString("fecha"));
                    movimiento.put("categoria", rs.getString("categoria"));

                    movimientos.add(movimiento);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return movimientos;
    }

    public Map<String, Object> getDashboard(int idUsuario) {

        Map<String, Object> resultado = new HashMap<>();

        resultado.put("ahorroAcumulado", getAhorroAcumulado(idUsuario));

        resultado.put("presupuestoActivo", getPresupuestoActivo(idUsuario));

        resultado.put("ultimosMovimientos", getUltimosMovimientos(idUsuario));

        return resultado;
    }
}
