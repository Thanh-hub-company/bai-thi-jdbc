package org.example.dao;

import org.example.config.DBConnection;
import org.example.model.Invoice;
import org.example.model.InvoiceDetail;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InvoiceDAO {

    // Kỹ thuật Xử lý Transaction khi tạo Đơn hàng (Thêm Invoice + Details + Trừ kho)
    public boolean createInvoice(Invoice invoice, List<InvoiceDetail> details) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Bắt đầu Transaction cực kỳ nghiêm ngặt

            // 1. Thêm mới Invoice
            String sqlInvoice = "INSERT INTO invoice (customer_id, total_amount) VALUES (?, ?) RETURNING id";
            int invoiceId = -1;
            try (PreparedStatement psInv = conn.prepareStatement(sqlInvoice)) {
                psInv.setInt(1, invoice.getCustomerId());
                psInv.setBigDecimal(2, invoice.getTotalAmount());
                try (ResultSet rs = psInv.executeQuery()) {
                    if (rs.next()) invoiceId = rs.getInt(1);
                }
            }

            if (invoiceId == -1) { conn.rollback(); return false; }

            // 2. Thêm Invoice_Detail & Cập nhật trừ kho hàng Product
            String sqlDetail = "INSERT INTO invoice_detail (invoice_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
            String sqlUpdateStock = "UPDATE product SET stock = stock - ? WHERE id = ?";

            try (PreparedStatement psDet = conn.prepareStatement(sqlDetail);
                 PreparedStatement psStock = conn.prepareStatement(sqlUpdateStock)) {

                for (InvoiceDetail d : details) {
                    // Thêm chi tiết đơn
                    psDet.setInt(1, invoiceId);
                    psDet.setInt(2, d.getProductId());
                    psDet.setInt(3, d.getQuantity());
                    psDet.setBigDecimal(4, d.getUnitPrice());
                    psDet.addBatch();

                    // Khấu trừ số lượng tồn kho
                    psStock.setInt(1, d.getQuantity());
                    psStock.setInt(2, d.getProductId());
                    psStock.addBatch();
                }
                psDet.executeBatch();
                psStock.executeBatch();
            }

            conn.commit(); // Thành công tất cả thì lưu dữ liệu dứt điểm
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            System.err.println("Lỗi Transaction tạo đơn hàng: " + e.getMessage());
            return false;
        } finally {
            if (conn != null) try { conn.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    public List<Invoice> getAllInvoices() {
        List<Invoice> list = new ArrayList<>();
        String sql = "SELECT i.*, c.name as customer_name FROM invoice i JOIN customer c ON i.customer_id = c.id ORDER BY i.id DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Invoice inv = new Invoice(rs.getInt("id"), rs.getInt("customer_id"),
                        rs.getTimestamp("created_at"), rs.getBigDecimal("total_amount"));
                inv.setCustomerName(rs.getString("customer_name"));
                list.add(inv);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public void showInvoiceDetails(int invoiceId) {
        String sql = "SELECT d.*, p.name FROM invoice_detail d JOIN product p ON d.product_id = p.id WHERE d.invoice_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, invoiceId);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("   -> Chi tiết mặt hàng:");
                while (rs.next()) {
                    System.out.printf("      + %-25s | SL: %-2d | Giá bán: %,.0fđ\n",
                            rs.getString("name"), rs.getInt("quantity"), rs.getBigDecimal("unit_price"));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public List<Invoice> searchByCustomerName(String name) {
        List<Invoice> list = new ArrayList<>();
        String sql = "SELECT i.*, c.name as customer_name FROM invoice i JOIN customer c ON i.customer_id = c.id WHERE c.name ILIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + name + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Invoice inv = new Invoice(rs.getInt("id"), rs.getInt("customer_id"), rs.getTimestamp("created_at"), rs.getBigDecimal("total_amount"));
                    inv.setCustomerName(rs.getString("customer_name"));
                    list.add(inv);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Invoice> searchByDate(String dateStr) {
        List<Invoice> list = new ArrayList<>();
        String sql = "SELECT i.*, c.name as customer_name FROM invoice i JOIN customer c ON i.customer_id = c.id WHERE i.created_at::DATE = ?::DATE";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dateStr);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Invoice inv = new Invoice(rs.getInt("id"), rs.getInt("customer_id"), rs.getTimestamp("created_at"), rs.getBigDecimal("total_amount"));
                    inv.setCustomerName(rs.getString("customer_name"));
                    list.add(inv);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // ĐỌC DỮ LIỆU TỪ CÁC VIEWS DOANH THU ĐÃ KHỞI TẠO TRONG DATABASE
    public void printRevenueReport() {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.println("\n=== ĐỌC THỐNG KÊ DOANH THU TỪ DATABASE VIEWS ===");

            // 1. Doanh thu theo Ngày
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM v_revenue_by_day")) {
                System.out.println("\n[Doanh thu theo ngày]");
                while (rs.next()) {
                    System.out.printf("   Ngày: %s | Số HD: %-2d | Tổng tiền: %,.0f VNĐ\n", rs.getDate("sale_date"), rs.getInt("invoice_count"), rs.getBigDecimal("total_revenue"));
                }
            }
            // 2. Doanh thu theo Tháng
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM v_revenue_by_month")) {
                System.out.println("\n[Doanh thu theo tháng]");
                while (rs.next()) {
                    System.out.printf("   Tháng/Năm: %02d/%d | Số HD: %-2d | Tổng tiền: %,.0f VNĐ\n", rs.getInt("sale_month"), rs.getInt("sale_year"), rs.getInt("invoice_count"), rs.getBigDecimal("total_revenue"));
                }
            }
            // 3. Doanh thu theo Năm
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM v_revenue_by_year")) {
                System.out.println("\n[Doanh thu theo năm]");
                while (rs.next()) {
                    System.out.printf("   Năm: %d | Số HD: %-2d | Tổng tiền: %,.0f VNĐ\n", rs.getInt("sale_year"), rs.getInt("invoice_count"), rs.getBigDecimal("total_revenue"));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }
}