package org.example.service;

import org.example.dao.CustomerDAO;
import org.example.dao.InvoiceDAO;
import org.example.dao.ProductDAO;
import org.example.model.Customer;
import org.example.model.Invoice;
import org.example.model.InvoiceDetail;
import org.example.model.Product;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class InvoiceService {
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final ProductDAO productDAO = new ProductDAO();

    public void createNewInvoice(Scanner sc) {
        System.out.println("\n-- LẬP HÓA ĐƠN MUA BÁN MỚI --");
        System.out.print("Nhập mã khách hàng mua: ");
        int custId = Integer.parseInt(sc.nextLine());
        Customer customer = customerDAO.getById(custId);
        if (customer == null) {
            System.out.println("❌ Không tìm thấy khách hàng này!");
            return;
        }

        List<InvoiceDetail> details = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        while (true) {
            System.out.print("Nhập mã sản phẩm điện thoại muốn mua (hoặc nhấn số 0 để kết thúc chọn): ");
            int prodId = Integer.parseInt(sc.nextLine());
            if (prodId == 0) break;

            Product product = productDAO.getById(prodId);
            if (product == null) {
                System.out.println("❌ Sản phẩm không tồn tại!");
                continue;
            }

            System.out.print("Nhập số lượng cần mua (Tồn kho: " + product.getStock() + "): ");
            int qty = Integer.parseInt(sc.nextLine());
            if (qty <= 0 || qty > product.getStock()) {
                System.out.println("❌ Số lượng mua không hợp lệ hoặc vượt quá hàng trong kho!");
                continue;
            }

            InvoiceDetail detail = new InvoiceDetail(0, 0, prodId, qty, product.getPrice());
            details.add(detail);

            BigDecimal cost = product.getPrice().multiply(new BigDecimal(qty));
            totalAmount = totalAmount.add(cost);
            System.out.println("-> Đã thêm vào giỏ hàng.");
        }

        if (details.isEmpty()) {
            System.out.println("Đơn hàng rỗng. Đã hủy bỏ.");
            return;
        }

        Invoice invoice = new Invoice(0, custId, null, totalAmount);
        if (invoiceDAO.createInvoice(invoice, details)) {
            System.out.println("🎉 Đơn hàng đã được ghi nhận thành công và tự động trừ kho!");
        } else {
            System.out.println("❌ Tạo hóa đơn thất bại.");
        }
    }

    public void showAll() {
        List<Invoice> list = invoiceDAO.getAllInvoices();
        if (list.isEmpty()) { System.out.println("Chưa có đơn hàng nào."); return; }
        for (Invoice i : list) {
            System.out.printf("Mã HĐ: %-3d | Khách hàng: %-20s | Ngày tạo: %s | Tổng tiền: %,.0fđ\n",
                    i.getId(), i.getCustomerName(), i.getCreatedAt(), i.getTotalAmount());
            invoiceDAO.showInvoiceDetails(i.getId());
        }
    }

    public void searchInvoice(Scanner sc) {
        System.out.println("\n--- TÌM KIẾM HÓA ĐƠN ---");
        System.out.println("1. Tìm theo tên khách hàng gần đúng");
        System.out.println("2. Tìm theo ngày xuất hóa đơn (yyyy-MM-dd)");
        System.out.print("Chọn tiêu chí tìm: ");
        String choice = sc.nextLine();
        List<Invoice> results = new ArrayList<>();

        if ("1".equals(choice)) {
            System.out.print("Nhập từ khóa tên khách hàng: ");
            results = invoiceDAO.searchByCustomerName(sc.nextLine().trim());
        } else if ("2".equals(choice)) {
            System.out.print("Nhập ngày (định dạng yyyy-MM-dd): ");
            results = invoiceDAO.searchByDate(sc.nextLine().trim());
        } else {
            System.out.println("Lựa chọn không hợp lệ!");
            return;
        }

        if (results.isEmpty()) System.out.println("Không tìm thấy hóa đơn nào khớp.");
        else {
            for (Invoice i : results) {
                System.out.printf("Mã HĐ: %-3d | Khách hàng: %-20s | Ngày tạo: %s | Tổng số tiền: %,.0fđ\n",
                        i.getId(), i.getCustomerName(), i.getCreatedAt(), i.getTotalAmount());
                invoiceDAO.showInvoiceDetails(i.getId());
            }
        }
    }

    public void viewDashboard() {
        invoiceDAO.printRevenueReport();
    }
}
