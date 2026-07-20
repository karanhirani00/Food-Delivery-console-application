package com.fooddeliveryapp.repository;

import com.fooddeliveryapp.db.DBConnection;
import com.fooddeliveryapp.enums.OrderStatus;
import com.fooddeliveryapp.enums.PaymentMethod;
import com.fooddeliveryapp.enums.PaymentStatus;
import com.fooddeliveryapp.model.menu.MenuItem;
import com.fooddeliveryapp.model.order.Order;
import com.fooddeliveryapp.model.order.OrderItem;
import com.fooddeliveryapp.model.user.Customer;
import com.fooddeliveryapp.model.user.DeliveryAgent;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class OrderRepository {

    private final UserRepository userRepository = new UserRepository();
    private final MenuItemRepository menuItemRepository = new MenuItemRepository();

    public Order save(Order order) throws SQLException {
        String sql = "insert into orders(customer_id, delivery_agent_id, address_id, payment_method, payment_status, status, total_amount) " +
                "values (?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, order.getCustomer().getId());
            if (order.getDeliveryAgent() != null) {
                ps.setInt(2, order.getDeliveryAgent().getId());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setInt(3, order.getAddress().getId());
            ps.setString(4, order.getPaymentMethod().name());
            ps.setString(5, order.getPaymentStatus() == null ? null : order.getPaymentStatus().name());
            ps.setString(6, order.getStatus().name());
            ps.setDouble(7, order.getTotalAmount());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) order.setId(rs.getInt(1));
        }

        saveOrderItems(order);
        return order;
    }

    private void saveOrderItems(Order order) throws SQLException {
        String sql = "insert into order_items(order_id, menu_item_id, quantity, price_at_order) values (?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (OrderItem item : order.getOrderItems()) {
                ps.setInt(1, order.getId());
                ps.setInt(2, item.getMenuItem().getId());
                ps.setInt(3, item.getQuantity());
                ps.setDouble(4, item.getPriceAtOrder());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public void updateStatus(int orderId, OrderStatus status) throws SQLException {
        runUpdate("update orders set status = ? where id = ?", status.name(), orderId);
    }



    public void assignDeliveryAgent(int orderId, int agentId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("update orders set delivery_agent_id = ? where id = ?")) {
            ps.setInt(1, agentId);
            ps.setInt(2, orderId);
            ps.executeUpdate();
        }
    }

    private void runUpdate(String sql, String value, int orderId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, value);
            ps.setInt(2, orderId);
            ps.executeUpdate();
        }
    }

    public Order findById(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("select * from orders where id = ?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        }
    }

    public List<Order> findByCustomer(int customerId) throws SQLException {
        return runListQuery("select * from orders where customer_id = ?", customerId);
    }

    public List<Order> findByDeliveryAgent(int agentId) throws SQLException {
        return runListQuery("select * from orders where delivery_agent_id = ?", agentId);
    }

    private List<Order> runListQuery(String sql, int param) throws SQLException {
        List<Order> orders = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, param);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) orders.add(mapRow(rs));
        }
        return orders;
    }

    public List<Order> findPending() throws SQLException {
        return runListQuery("select * from orders where status = 'PENDING'");
    }

    public List<Order> findAll() throws SQLException {
        return runListQuery("select * from orders");
    }

    private List<Order> runListQuery(String sql) throws SQLException {
        List<Order> orders = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) orders.add(mapRow(rs));
        }
        return orders;
    }

    private List<OrderItem> findOrderItems(int orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("select * from order_items where order_id = ?")) {
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                MenuItem menuItem = menuItemRepository.findById(rs.getInt("menu_item_id"));
                items.add(new OrderItem(menuItem, rs.getInt("quantity"), rs.getDouble("price_at_order")));
            }
        }
        return items;
    }

    private Order mapRow(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setCustomer((Customer) userRepository.findById(rs.getInt("customer_id")));

        int agentId = rs.getInt("delivery_agent_id");
        if (!rs.wasNull()) {
            order.setDeliveryAgent((DeliveryAgent) userRepository.findById(agentId));
        }

        order.setAddress(userRepository.findAddressById(rs.getInt("address_id")));
        order.setPaymentMethod(PaymentMethod.valueOf(rs.getString("payment_method")));

        String payStatus = rs.getString("payment_status");
        order.setPaymentStatus(payStatus == null ? null : PaymentStatus.valueOf(payStatus));

        order.setStatus(OrderStatus.valueOf(rs.getString("status")));
        order.setTotalAmount(rs.getDouble("total_amount"));
        order.setOrderItems(findOrderItems(order.getId()));
        return order;
    }
}
