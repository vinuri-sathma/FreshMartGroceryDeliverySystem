package com.freshmart.controller;

import com.freshmart.model.Order;
import com.freshmart.model.OrderStatus;
import com.freshmart.model.Product;
import com.freshmart.model.StockStatus;

import java.sql.SQLException;
import java.util.List;

public class AdminDashboardController {

    private final AuthenticationController authenticationController;
    private final ProductController productController;
    private final OrderController orderController;

    public AdminDashboardController(
            AuthenticationController authenticationController,
            ProductController productController,
            OrderController orderController) {

        this.authenticationController = authenticationController;
        this.productController = productController;
        this.orderController = orderController;
    }

    public DashboardData getDashboardData() throws SQLException {

        requireAdmin();

        List<Product> products =
                productController.getAllProducts();

        List<Order> orders =
                orderController.getAllOrders();

        int totalProducts = products.size();
        int lowStockProducts = 0;
        int outOfStockProducts = 0;
        int totalOrders = orders.size();
        int pendingOrders = 0;
        int deliveredOrders = 0;

        // Count products according to their current stock status.
        for (Product product : products) {

            if (product.getStockStatus() == StockStatus.LOW_STOCK) {
                lowStockProducts++;

            } else if (product.getStockStatus()
                    == StockStatus.OUT_OF_STOCK) {
                outOfStockProducts++;
            }
        }

        // Count orders according to their current status.
        for (Order order : orders) {

            if (order.getStatus() == OrderStatus.PENDING) {
                pendingOrders++;

            } else if (order.getStatus() == OrderStatus.DELIVERED) {
                deliveredOrders++;
            }
        }

        List<Order> recentOrders = orders.stream()
                .limit(5)
                .toList();

        return new DashboardData(
                totalProducts,
                lowStockProducts,
                outOfStockProducts,
                totalOrders,
                pendingOrders,
                deliveredOrders,
                recentOrders
        );
    }

    private void requireAdmin() {

        if (!authenticationController.isAdmin()) {

            throw new IllegalStateException(
                    "Administrator access is required.");
        }
    }

    public static class DashboardData {

        private final int totalProducts;
        private final int lowStockProducts;
        private final int outOfStockProducts;
        private final int totalOrders;
        private final int pendingOrders;
        private final int deliveredOrders;
        private final List<Order> recentOrders;

        public DashboardData(
                int totalProducts,
                int lowStockProducts,
                int outOfStockProducts,
                int totalOrders,
                int pendingOrders,
                int deliveredOrders,
                List<Order> recentOrders) {

            this.totalProducts = totalProducts;
            this.lowStockProducts = lowStockProducts;
            this.outOfStockProducts = outOfStockProducts;
            this.totalOrders = totalOrders;
            this.pendingOrders = pendingOrders;
            this.deliveredOrders = deliveredOrders;
            this.recentOrders = List.copyOf(recentOrders);
        }

        public int getTotalProducts() {
            return totalProducts;
        }

        public int getLowStockProducts() {
            return lowStockProducts;
        }

        public int getOutOfStockProducts() {
            return outOfStockProducts;
        }

        public int getTotalOrders() {
            return totalOrders;
        }

        public int getPendingOrders() {
            return pendingOrders;
        }

        public int getDeliveredOrders() {
            return deliveredOrders;
        }

        public List<Order> getRecentOrders() {
            return recentOrders;
        }
    }
}