/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.misaldo.controller;

import com.example.misaldo.model.Category;
import com.example.misaldo.model.CategoryType;
import com.example.misaldo.model.budget;
import com.example.misaldo.model.Transaction;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Alejandro
 */
@Repository
public class TransactionController {

    Configuration conf = new Configuration();

    @Autowired
    private DataSource dataSource;

    private final PeriodController pc;
    private final CategoryController cc;

    public TransactionController(PeriodController pc, CategoryController cc) {
        this.pc = pc;
        this.cc = cc;
    }

    private static String fields = " t.id, t.id_periodo, t.id_categoria, c.nombre, tc.descripcion, t.descripcion, t.cantidad, t.id_tipo, t.fecha, p.nombre ";
    private static String leftJoinType = "\n LEFT JOIN tipo_categoria tc ON tc.id_tipo = t.id_tipo\n"
            + "LEFT JOIN categoria c ON c.id = t.id_categoria \n"
            + "INNER JOIN presupuesto p ON p.id = t.id_periodo \n";
    private static String whereClausule = "\n WHERE p.id_usuario = ? \n";

    public List<Transaction> getTransactions(int idUsuario) {

        List<Transaction> l = new ArrayList();
        String sql = "SELECT " + fields + " FROM transaccion t" + leftJoinType
                + whereClausule;

        //System.out.println("Consulta de Categorias ----> "  + sql);
        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    Transaction t = new Transaction();

                    t.setId(rs.getInt("t.id"));
                    t.setIdPeriodo(new budget());
                    t.getIdPeriodo().setId(rs.getInt("t.id_periodo"));
                    t.getIdPeriodo().setNombre(rs.getString("p.nombre"));
                    t.setIdCategoria(new Category());
                    t.getIdCategoria().setId(rs.getInt("t.id_categoria"));
                    t.getIdCategoria().setNombre(rs.getString("c.nombre"));
                    t.setDescripcion(rs.getString("t.descripcion"));
                    t.setCantidad(rs.getFloat("t.cantidad"));
                    t.setIdTipo(rs.getInt("t.id_tipo"));
                    t.setFecha(rs.getDate("t.fecha"));

                    l.add(t);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("ERROR: something fails searching transactions", e);
        }

        return l;
    }

    public List<Transaction> getTransactionsByBudget(int idPresupuesto, int idUsuario) {

        List<Transaction> l = new ArrayList<>();

        String sql = "SELECT "
                + "t.id AS id_transaccion, "
                + "t.id_periodo, "
                + "t.id_categoria, "
                + "tc.descripcion AS tipo_categoria, "
                + "t.descripcion AS descripcion_transaccion, "
                + "t.cantidad, "
                + "t.id_tipo, "
                + "t.fecha, "
                + "p.nombre AS nombre_presupuesto "
                + "FROM transaccion t "
                + "LEFT JOIN tipo_categoria tc ON tc.id_tipo = t.id_tipo "
                + "INNER JOIN presupuesto p ON p.id = t.id_periodo "
                + "WHERE p.id_usuario = ? "
                + "AND t.id_periodo = ?";

        System.out.println("Consulta de transacciones ----> " + sql);

        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ps.setInt(2, idPresupuesto);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Transaction t = new Transaction();

                    t.setId(rs.getInt("id_transaccion"));

                    t.setIdPeriodo(new budget());
                    t.getIdPeriodo().setId(rs.getInt("id_periodo"));

                    t.setIdCategoria(new Category());
                    t.getIdCategoria().setId(rs.getInt("id_categoria"));
                    t.getIdCategoria().setNombre(rs.getString("tipo_categoria"));

                    t.setDescripcion(rs.getString("descripcion_transaccion"));
                    t.setCantidad(rs.getFloat("cantidad"));
                    t.setIdTipo(rs.getInt("id_tipo"));
                    t.setFecha(rs.getDate("fecha"));

                    l.add(t);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("ERROR: something fails searching transactions", e);
        }

        return l;
    }

    public Transaction getTransaction(int id) {

        Transaction t = new Transaction();
        String sql = "SELECT " + fields + " FROM transaccion t" + leftJoinType
                + " WHERE t.id = ?";

        //System.out.println("Consulta de Categorias ----> "  + sql);
        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    t.setId(rs.getInt("t.id"));
                    t.setIdPeriodo(new budget());
                    t.getIdPeriodo().setId(rs.getInt("t.id_periodo"));
                    t.getIdPeriodo().setNombre(rs.getString("p.nombre"));
                    t.setIdCategoria(new Category());
                    t.getIdCategoria().setId(rs.getInt("t.id_categoria"));
                    t.getIdCategoria().setNombre(rs.getString("c.nombre"));
                    t.setDescripcion(rs.getString("t.descripcion"));
                    t.setCantidad(rs.getFloat("t.cantidad"));
                    t.setIdTipo(rs.getInt("t.id_tipo"));
                    t.setFecha(rs.getDate("t.fecha"));

                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("ERROR: something fails searching transactions", e);
        }

        return t;
    }

    public boolean setTransaction(Transaction t) {
        boolean b = false;

        String sql;
        Transaction temp = new Transaction();
        if (t.getId() > 0) {
            temp = getTransaction(t.getId());
        }

        if (t.getId() == 0) {
            sql = "INSERT INTO transaccion "
                    + "(id_periodo, id_categoria, descripcion, cantidad, id_tipo, fecha) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
        } else {
            sql = "INSERT INTO transaccion "
                    + "(id, id_periodo, id_categoria, descripcion, cantidad, id_tipo, fecha) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?) "
                    + "ON DUPLICATE KEY UPDATE "
                    + "id_periodo = VALUES(id_periodo), "
                    + "id_categoria = VALUES(id_categoria), "
                    + "descripcion = VALUES(descripcion), "
                    + "cantidad = VALUES(cantidad), "
                    + "id_tipo = VALUES(id_tipo), "
                    + "fecha = VALUES(fecha)";
        }

        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            int pos = 1;

            if (t.getId() != 0) {
                ps.setInt(pos++, t.getId());
            }

            ps.setInt(pos++, t.getIdPeriodo().getId());
            if (t.getIdCategoria() == null || t.getIdCategoria().getId() == 0) {
                t.getIdCategoria().setIdUsuario(t.getIdPeriodo().getIdUsuario().getId());
                cc.setCategory(t.getIdCategoria());

                t.setIdCategoria(cc.getCategoryByNameAndId(t.getIdPeriodo().getIdUsuario().getId(), t.getIdCategoria().getNombre()));
            }
            if (t.getIdCategoria() == null || t.getIdCategoria().getId() == 0) {
                ps.setNull(pos++, Types.INTEGER);
            } else {
                ps.setInt(pos++, t.getIdCategoria().getId());
            }

            ps.setString(pos++, t.getDescripcion());
            ps.setFloat(pos++, t.getCantidad());
            ps.setInt(pos++, t.getIdTipo());
            ps.setTimestamp(pos, new java.sql.Timestamp(t.getFecha().getTime()));

            b = ps.executeUpdate() > 0;

            if (b) {

                if (t.getId() == 0) {
                    pc.changeProgress(t.getIdPeriodo().getId(), t.getCantidad(), t.getIdTipo());
                } else {

                    int tipoAnterior = temp.getIdTipo();
                    int tipoContrario = (tipoAnterior == 2) ? 1 : 2;

                    pc.changeProgress(
                            temp.getIdPeriodo().getId(),
                            temp.getCantidad(),
                            tipoContrario
                    );
                    pc.changeProgress(
                            t.getIdPeriodo().getId(),
                            t.getCantidad(),
                            t.getIdTipo()
                    );
                }

                pc.actualizarPresupuestosPosteriores(t.getIdPeriodo().getIdUsuario().getId(),t.getIdPeriodo().getId());
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error guardando transacción", e);
        }

        return b;
    }

    public boolean updateTransactionsCategory(int idCategory) {

        String sql = "UPDATE transaccion SET id_categoria = NULL WHERE id_categoria = ?";

        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idCategory);

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            throw new RuntimeException("Error actualizando las transacciones", e);
        }
    }

    public boolean deleteTransaction(int id) {
        boolean b = false;

        Transaction t = getTransaction(id);

        String sql = "DELETE FROM transaccion WHERE id = ?";
        try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            b = ps.executeUpdate() > 0;

            if (b) {
                int tempTipo = 1;

                if (t.getIdTipo() == 1) {
                    tempTipo = 2;
                }

                pc.changeProgress(t.getIdPeriodo().getId(), t.getCantidad(), tempTipo);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error borrando la categoria", e);
        }
        return b;
    }
}
