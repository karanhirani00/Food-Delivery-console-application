package com.fooddeliveryapp.repository;

import com.fooddeliveryapp.db.DBConnection;
import com.fooddeliveryapp.model.cart.Cart;
import com.fooddeliveryapp.model.cart.CartItem;
import com.fooddeliveryapp.model.menu.MenuItem;
import com.fooddeliveryapp.model.user.Customer;

import java.sql.*;


public class CartRepository {

    private final MenuItemRepository menuItemRepository = new MenuItemRepository();


    private int getOrCreateCartId(int customerId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("select id from cart where customer_id = ?")) {
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("id");
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "insert into cart(customer_id, total_amount) values (?, 0)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, customerId);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            rs.next();
            return rs.getInt(1);
        }
    }

    public void addItem(int customerId, MenuItem menuItem, int quantity) throws SQLException {
        int cartId = getOrCreateCartId(customerId);
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "insert into cart_items(cart_id, menu_item_id, quantity) values (?,?,?)")) {
            ps.setInt(1, cartId);
            ps.setInt(2, menuItem.getId());
            ps.setInt(3, quantity);
            ps.executeUpdate();
        }
        refreshTotal(cartId);
    }

    public void updateItemQuantity(int customerId, int menuItemId, int quantity) throws SQLException {
        int cartId = getOrCreateCartId(customerId);
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "update cart_items set quantity = ? where cart_id = ? and menu_item_id = ?")) {
            ps.setInt(1, quantity);
            ps.setInt(2, cartId);
            ps.setInt(3, menuItemId);
            ps.executeUpdate();
        }
        refreshTotal(cartId);
    }

    public void removeItem(int customerId, int menuItemId) throws SQLException {
        int cartId = getOrCreateCartId(customerId);
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "delete from cart_items where cart_id = ? and menu_item_id = ?")) {
            ps.setInt(1, cartId);
            ps.setInt(2, menuItemId);
            ps.executeUpdate();
        }
        refreshTotal(cartId);
    }

    public void clearCart(int customerId) throws SQLException {
        int cartId = getOrCreateCartId(customerId);
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("delete from cart_items where cart_id = ?")) {
            ps.setInt(1, cartId);
            ps.executeUpdate();
        }
        refreshTotal(cartId);
    }

    public Cart loadCart(Customer customer) throws SQLException {
        Cart cart = new Cart(customer);
        int cartId = getOrCreateCartId(customer.getId());

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("select * from cart_items where cart_id = ?")) {
            ps.setInt(1, cartId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                MenuItem item = menuItemRepository.findById(rs.getInt("menu_item_id"));
                cart.addItem(new CartItem(item, rs.getInt("quantity")));
            }
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("select total_amount from cart where id = ?")) {
            ps.setInt(1, cartId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) cart.setTotalAmount(rs.getDouble("total_amount"));
        }
        return cart;
    }


    private void refreshTotal(int cartId) throws SQLException {
        double total = 0;
        String totalSql = "select coalesce(sum(ci.quantity * mi.price), 0) as total " +
                "from cart_items ci join menu_items mi on ci.menu_item_id = mi.id where ci.cart_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(totalSql)) {
            ps.setInt(1, cartId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) total = rs.getDouble("total");
        }
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("update cart set total_amount = ? where id = ?")) {
            ps.setDouble(1, total);
            ps.setInt(2, cartId);
            ps.executeUpdate();
        }
    }
}
