/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.misaldo.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Alejandro
 */
@Repository
public class StatisticsController {

    @Autowired
    private DataSource dataSource;

    public Map<String, Object> getStatistics(int idUsuario) {

        Map<String, Object> statistics = new LinkedHashMap<>();

        statistics.put("resumen", getResumen(idUsuario));
        statistics.put("gastosCategoria", getGastosCategoria(idUsuario));
        statistics.put("gastosPresupuesto", getGastosPresupuesto(idUsuario));
        statistics.put("evolucionSalario", getEvolucionSalario(idUsuario));
        statistics.put("ingresosGastos", getIngresosGastos(idUsuario));

        return statistics;
    }

    private Map<String, Object> getResumen(int idUsuario) {

        String sql = "SELECT\n"
                + " COALESCE(SUM(CASE WHEN t.id_tipo = 1 THEN t.cantidad ELSE 0 END), 0) AS total_gastos,\n"
                + "COALESCE(SUM(CASE WHEN t.id_tipo = 2 THEN t.cantidad ELSE 0 END), 0) AS total_ingresos,\n"
                + "COUNT(DISTINCT CASE\n"
                + "WHEN t.id_tipo = 1 THEN DATE_FORMAT(t.fecha, '%Y-%m')\n"
                + "END) AS meses_gastos,\n"
                + "COUNT(t.id) AS total_movimientos\n"
                + "FROM presupuesto p\n"
                + "LEFT JOIN transaccion t ON t.id_periodo = p.id\n"
                + "WHERE p.id_usuario = ? ";

        Map<String, Object> resultado = new LinkedHashMap<>();

        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    double gastos = rs.getDouble("total_gastos");
                    double ingresos = rs.getDouble("total_ingresos");
                    int meses = rs.getInt("meses_gastos");

                    double mediaMensual = meses > 0
                            ? gastos / meses : 0;

                    double porcentajeAhorro = ingresos > 0
                            ? ((ingresos - gastos) / ingresos) * 100 : 0;

                    resultado.put("totalGastos", gastos);
                    resultado.put("totalIngresos", ingresos);
                    resultado.put("mediaMensualGastos", mediaMensual);
                    resultado.put("porcentajeAhorro", porcentajeAhorro);
                    resultado.put("totalMovimientos", rs.getInt("total_movimientos"));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error obteniendo el resumen", e);
        }

        return resultado;
    }

    private List<Map<String, Object>> getGastosCategoria(int idUsuario) {

        List<Map<String, Object>> lista = new ArrayList<>();

        String sql = "SELECT COALESCE(c.nombre, 'Sin categoría') AS categoria,\n"
                + "SUM(t.cantidad) AS total\n"
                + " FROM transaccion t\n"
                + " INNER JOIN presupuesto p ON p.id = t.id_periodo\n"
                + "LEFT JOIN categoria c ON c.id = t.id_categoria\n"
                + "WHERE p.id_usuario = ?\n"
                + "AND t.id_tipo = 1\n"
                + "GROUP BY c.id, c.nombre\n"
                + "ORDER BY total DESC";

        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Map<String, Object> item = new LinkedHashMap<>();

                    item.put("categoria", rs.getString("categoria"));
                    item.put("total", rs.getDouble("total"));

                    lista.add(item);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error obteniendo gastos por categoría", e);
        }

        return lista;
    }

    private List<Map<String, Object>> getGastosPresupuesto(int idUsuario) {

        List<Map<String, Object>> lista = new ArrayList<>();

        String sql = "SELECT p.id AS idPresupuesto,\n"
                + "p.nombre AS presupuesto,\n"
                + "COALESCE(SUM(t.cantidad), 0) AS total\n"
                + "FROM presupuesto p\n"
                + "LEFT JOIN transaccion t ON t.id_periodo = p.id AND t.id_tipo = 1 \n"
                + "WHERE p.id_usuario = ?\n"
                + "GROUP BY p.id, p.nombre\n"
                + "ORDER BY p.id";

        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Map<String, Object> item = new LinkedHashMap<>();

                    item.put("idPresupuesto", rs.getInt("idPresupuesto"));
                    item.put("presupuesto", rs.getString("presupuesto"));
                    item.put("total", rs.getDouble("total"));

                    lista.add(item);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error obteniendo gastos por presupuesto", e);
        }

        return lista;
    }

    private List<Map<String, Object>> getEvolucionSalario(int idUsuario) {

        List<Map<String, Object>> lista = new ArrayList<>();

        String sql = "SELECT p.id AS idPresupuesto, p.nombre AS presupuesto, s.descripcion, s.cantidad, COALESCE(s.fecha_cobrado, p.fecha_inicio) AS fecha\n"
                + "FROM presupuesto p\n"
                + "INNER JOIN salario s ON s.id = p.id_salario\n"
                + "WHERE p.id_usuario = ?\n"
                + "ORDER BY fecha ASC, p.id ASC";

        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Map<String, Object> item = new LinkedHashMap<>();

                    item.put("idPresupuesto", rs.getInt("idPresupuesto"));
                    item.put("presupuesto", rs.getString("presupuesto"));
                    item.put("descripcion", rs.getString("descripcion"));
                    item.put("cantidad", rs.getDouble("cantidad"));
                    item.put("fecha", rs.getString("fecha"));

                    lista.add(item);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error obteniendo evolución del salario", e);
        }

        return lista;
    }

    private List<Map<String, Object>> getIngresosGastos(int idUsuario) {

        List<Map<String, Object>> lista = new ArrayList<>();

        String sql = "SELECT p.id AS idPresupuesto, p.nombre AS presupuesto,\n"
                + "COALESCE(SUM(CASE WHEN t.id_tipo = 2\n"
                + "THEN t.cantidad ELSE 0 END), 0) AS ingresos,\n"
                + "COALESCE(SUM(CASE WHEN t.id_tipo = 1\n"
                + "THEN t.cantidad ELSE 0 END), 0) AS gastos\n"
                + "FROM presupuesto p\n"
                + "LEFT JOIN transaccion t ON t.id_periodo = p.id\n"
                + "WHERE p.id_usuario = ?\n"
                + "GROUP BY p.id, p.nombre\n"
                + "ORDER BY p.id";

        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Map<String, Object> item = new LinkedHashMap<>();

                    item.put("idPresupuesto", rs.getInt("idPresupuesto"));
                    item.put("presupuesto", rs.getString("presupuesto"));
                    item.put("ingresos", rs.getDouble("ingresos"));
                    item.put("gastos", rs.getDouble("gastos"));

                    lista.add(item);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error obteniendo ingresos y gastos", e);
        }

        return lista;
    }
}
