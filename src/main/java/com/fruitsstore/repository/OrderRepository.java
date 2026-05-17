package com.fruitsstore.repository;

import com.fruitsstore.model.Order;
import com.fruitsstore.model.OrderItem;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class OrderRepository {

    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;
    private final SimpleJdbcInsert orderInsert;
    private final SimpleJdbcInsert orderItemInsert;

    public OrderRepository(NamedParameterJdbcTemplate namedParameterJdbcTemplate, DataSource dataSource) {
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;

        this.orderInsert = new SimpleJdbcInsert(dataSource)
                .withTableName("orders")
                .usingGeneratedKeyColumns("id");

        this.orderItemInsert = new SimpleJdbcInsert(dataSource)
                .withTableName("order_item")
                .usingGeneratedKeyColumns("id");
    }

    // ✅ RowMapper for Order - Matches your model fields
    private final RowMapper<Order> orderRowMapper = (rs, rowNum) -> {
        Order order = new Order();
        order.setId(rs.getLong("id"));
        order.setOrderNumber(rs.getString("order_id"));  // DB: order_id → Model: orderNumber
        order.setCustomerId(rs.getLong("customer_id"));
        order.setTotalAmount(rs.getBigDecimal("total_price"));  // DB: total_price → Model: totalAmount
        order.setStatus(Order.OrderStatus.valueOf(rs.getString("status")));  // String → Enum
        order.setPaymentStatus(Order.PaymentStatus.valueOf(rs.getString("payment_status")));  // String → Enum

        // Convert Timestamp → LocalDateTime
        Timestamp orderDate = rs.getTimestamp("order_date");
        order.setOrderDate(orderDate != null ? orderDate.toLocalDateTime() : null);

        order.setDeliveryAddress(rs.getString("delivery_address"));  // Optional field
        // Note: items list is loaded separately via findItemsByOrderId()
        return order;
    };

    // RowMapper for OrderItem
    private final RowMapper<OrderItem> orderItemRowMapper = (rs, rowNum) -> {
        OrderItem item = new OrderItem();
        item.setId(rs.getLong("id"));
        item.setOrderId(rs.getLong("order_id"));
        item.setFruitId(rs.getLong("fruit_id"));
        item.setQuantity(rs.getInt("quantity"));
        item.setPrice(rs.getBigDecimal("price"));
        return item;
    };

    // Save Order - Maps model fields to DB columns
    public Order save(Order order) {
        Map<String, Object> params = new HashMap<>();
        params.put("order_id", order.getOrderNumber());  // Model: orderNumber → DB: order_id
        params.put("customer_id", order.getCustomerId());
        params.put("total_price", order.getTotalAmount());  // Model: totalAmount → DB: total_price
        params.put("status", order.getStatus() != null ? order.getStatus().name() : "PENDING");  // Enum → String
        params.put("payment_status", order.getPaymentStatus() != null ? order.getPaymentStatus().name() : "UNPAID");  // Enum → String

        // Convert LocalDateTime → Timestamp for DB
        LocalDateTime orderDate = order.getOrderDate();
        params.put("order_date", orderDate != null ? Timestamp.valueOf(orderDate) : new Timestamp(System.currentTimeMillis()));

        Number newId = orderInsert.executeAndReturnKey(params);
        order.setId(newId.longValue());
        return order;
    }

    // Save OrderItem
    public OrderItem saveOrderItem(OrderItem item) {
        Map<String, Object> params = new HashMap<>();
        params.put("order_id", item.getOrderId());
        params.put("fruit_id", item.getFruitId());
        params.put("quantity", item.getQuantity());
        params.put("price", item.getPrice());

        Number newId = orderItemInsert.executeAndReturnKey(params);
        item.setId(newId.longValue());
        return item;
    }

    // Find Order by ID
    public Optional<Order> findById(Long id) {
        String sql = "SELECT * FROM orders WHERE id = :id";
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("id", id);
        List<Order> orders = namedParameterJdbcTemplate.query(sql, params, orderRowMapper);

        if (!orders.isEmpty()) {
            Order order = orders.get(0);
            // Load items separately
            order.setItems(findItemsByOrderId(order.getId()));
            return Optional.of(order);
        }
        return Optional.empty();
    }

    // Find OrderItem by ID
    public Optional<OrderItem> findItemById(Long id) {
        String sql = "SELECT * FROM order_item WHERE id = :id";
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("id", id);
        List<OrderItem> items = namedParameterJdbcTemplate.query(sql, params, orderItemRowMapper);
        return items.isEmpty() ? Optional.empty() : Optional.of(items.get(0));
    }

    // Find Order Items by Order ID
    public List<OrderItem> findItemsByOrderId(Long orderId) {
        String sql = "SELECT * FROM order_item WHERE order_id = :orderId";
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("orderId", orderId);
        return namedParameterJdbcTemplate.query(sql, params, orderItemRowMapper);
    }

    // Find Orders by Customer ID
    public List<Order> findByCustomerId(Long customerId) {
        String sql = "SELECT * FROM orders WHERE customer_id = :customerId ORDER BY order_date DESC";
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("customerId", customerId);
        List<Order> orders = namedParameterJdbcTemplate.query(sql, params, orderRowMapper);

        // Load items for each order
        for (Order order : orders) {
            order.setItems(findItemsByOrderId(order.getId()));
        }
        return orders;
    }

    // Find Order by Order Number
    public Optional<Order> findByOrderNumber(String orderNumber) {
        String sql = "SELECT * FROM orders WHERE order_id = :orderNumber";
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("orderNumber", orderNumber);
        List<Order> orders = namedParameterJdbcTemplate.query(sql, params, orderRowMapper);

        if (!orders.isEmpty()) {
            Order order = orders.get(0);
            order.setItems(findItemsByOrderId(order.getId()));
            return Optional.of(order);
        }
        return Optional.empty();
    }

    // Update Payment Status (Enum → String)
    public void updatePaymentStatus(Long orderId, Order.PaymentStatus status) {
        String sql = "UPDATE orders SET payment_status = :status WHERE id = :id";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", orderId)
                .addValue("status", status != null ? status.name() : "UNPAID");
        namedParameterJdbcTemplate.update(sql, params);
    }

    // Update Order Status (Enum → String)
    public void updateOrderStatus(Long orderId, Order.OrderStatus status) {
        String sql = "UPDATE orders SET status = :status WHERE id = :id";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", orderId)
                .addValue("status", status != null ? status.name() : "PENDING");
        namedParameterJdbcTemplate.update(sql, params);
    }

    // Update Order with all fields
    public void update(Order order) {
        String sql = "UPDATE orders SET order_id = :orderNumber, customer_id = :customerId, " +
                "total_price = :totalAmount, status = :status, payment_status = :paymentStatus, " +
                "order_date = :orderDate, delivery_address = :deliveryAddress WHERE id = :id";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", order.getId())
                .addValue("orderNumber", order.getOrderNumber())
                .addValue("customerId", order.getCustomerId())
                .addValue("totalAmount", order.getTotalAmount())
                .addValue("status", order.getStatus() != null ? order.getStatus().name() : "PENDING")
                .addValue("paymentStatus", order.getPaymentStatus() != null ? order.getPaymentStatus().name() : "UNPAID")
                .addValue("orderDate", order.getOrderDate() != null ? Timestamp.valueOf(order.getOrderDate()) : new Timestamp(System.currentTimeMillis()))
                .addValue("deliveryAddress", order.getDeliveryAddress());

        namedParameterJdbcTemplate.update(sql, params);
    }
}