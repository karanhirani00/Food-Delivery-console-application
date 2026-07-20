package com.fooddeliveryapp.repository;

import com.fooddeliveryapp.db.DBConnection;
import com.fooddeliveryapp.enums.Role;
import com.fooddeliveryapp.model.user.Address;
import com.fooddeliveryapp.model.user.Admin;
import com.fooddeliveryapp.model.user.Customer;
import com.fooddeliveryapp.model.user.DeliveryAgent;
import com.fooddeliveryapp.model.user.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {


    public User save(User user) throws SQLException {
        String sql = "insert into users(name, email, phone, password, role) values (?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getPassword());
            ps.setString(5, user.getRole().name());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) user.setId(rs.getInt(1));
        }

        if (user.getRole() == Role.DELIVERY_AGENT) {
            saveDeliveryAgentDetails((DeliveryAgent) user);
        }
        return user;
    }

    private void saveDeliveryAgentDetails(DeliveryAgent agent) throws SQLException {
        String sql = "insert into delivery_agent_details(user_id, available) values (?, true)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, agent.getId());
            ps.executeUpdate();
        }
    }

    public User findByEmail(String email) throws SQLException {
        String sql = "select * from users where email = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        }
    }

    public User findById(int id) throws SQLException {
        String sql = "select * from users where id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        }
    }

    public List<User> findAll() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "select * from users";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) users.add(mapRow(rs));
        }
        return users;
    }

    public List<DeliveryAgent> findAvailableAgents() throws SQLException {
        List<DeliveryAgent> agents = new ArrayList<>();
        String sql = "select u.* from users u join delivery_agent_details d on u.id = d.user_id " +
                "where d.available = true";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) agents.add((DeliveryAgent) mapRow(rs));
        }
        return agents;
    }


    public void update(User user) throws SQLException {
        String sql = "update users set name=?, email=?, phone=?, password=? where id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getPassword());
            ps.setInt(5, user.getId());
            ps.executeUpdate();
        }

        if (user instanceof DeliveryAgent agent) {
            String sql2 = "update delivery_agent_details set available=? where user_id=?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql2)) {
                ps.setBoolean(1, agent.isAvailable());
                ps.setInt(2, agent.getId());
                ps.executeUpdate();
            }
        }
    }


    public Address saveAddress(Address address) throws SQLException {
        String sql = "insert into addresses(customer_id, address_name) values (?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, address.getCustomerId());
            ps.setString(2, address.getAddressName());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) address.setId(rs.getInt(1));
        }
        return address;
    }

    public List<Address> findAddressesByCustomer(int customerId) throws SQLException {
        List<Address> addresses = new ArrayList<>();
        String sql = "select * from addresses where customer_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                addresses.add(new Address(rs.getInt("id"), rs.getString("address_name"), rs.getInt("customer_id")));
            }
        }
        return addresses;
    }

    public Address findAddressById(int addressId) throws SQLException {
        String sql = "select * from addresses where id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, addressId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Address(rs.getInt("id"), rs.getString("address_name"), rs.getInt("customer_id"));
            }
        }
        return null;
    }

    private User mapRow(ResultSet rs) throws SQLException {
        Role role = Role.valueOf(rs.getString("role"));
        int id = rs.getInt("id");

        User user = switch (role) {
            case CUSTOMER -> {
                Customer customer = new Customer();
                customer.setId(id);
                customer.setAddresses(findAddressesByCustomer(id));
                customer.setCart(new CartRepository().loadCart(customer));
                yield customer;
            }
            case DELIVERY_AGENT -> {
                DeliveryAgent agent = new DeliveryAgent();
                loadAgentAvailability(agent, id);
                yield agent;
            }
            case ADMIN -> new Admin();
        };

        user.setId(id);
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setPassword(rs.getString("password"));
        user.setRole(role);
        return user;
    }

    private void loadAgentAvailability(DeliveryAgent agent, int userId) throws SQLException {
        String sql = "select available from delivery_agent_details where user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                agent.setAvailable(rs.getBoolean("available"));
            }
        }
    }
}
