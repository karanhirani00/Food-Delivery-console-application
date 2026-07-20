package com.fooddeliveryapp.repository;

import com.fooddeliveryapp.db.DBConnection;
import com.fooddeliveryapp.enums.Category;
import com.fooddeliveryapp.model.menu.MenuItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class MenuItemRepository {

    public MenuItem save(MenuItem item) throws SQLException {
        String sql = "insert into menu_items(name, price, category, available) values (?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, item.getName());
            ps.setDouble(2, item.getPrice());
            ps.setString(3, item.getCategory().name());
            ps.setBoolean(4, item.isAvailable());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) item.setId(rs.getInt(1));
        }
        return item;
    }

    public MenuItem findById(int id) throws SQLException {
        String sql = "select * from menu_items where id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
             ps.setInt(1, id);
             ResultSet rs = ps.executeQuery();
             return rs.next() ? mapRow(rs) : null;
        }
    }

    public List<MenuItem> findAll() throws SQLException {
        return runListQuery("select * from menu_items");
    }

    public List<MenuItem> findAvailable() throws SQLException {
        return runListQuery("select * from menu_items where available = true");
    }

    private List<MenuItem> runListQuery(String sql) throws SQLException {
        List<MenuItem> items = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) items.add(mapRow(rs));
        }
        return items;
    }

    public void update(MenuItem item) throws SQLException {
        String sql = "update menu_items set name=?, price=?, category=?, available=? where id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, item.getName());
            ps.setDouble(2, item.getPrice());
            ps.setString(3, item.getCategory().name());
            ps.setBoolean(4, item.isAvailable());
            ps.setInt(5, item.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("delete from menu_items where id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private MenuItem mapRow(ResultSet rs) throws SQLException {
        MenuItem item = new MenuItem();
        item.setId(rs.getInt("id"));
        item.setName(rs.getString("name"));
        item.setPrice(rs.getDouble("price"));
        item.setCategory(Category.valueOf(rs.getString("category")));
        item.setAvailable(rs.getBoolean("available"));
        return item;
    }
}
