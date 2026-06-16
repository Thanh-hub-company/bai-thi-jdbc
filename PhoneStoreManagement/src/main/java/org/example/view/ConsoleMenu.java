package org.example.view;

import org.example.service.CustomerService;
import org.example.service.InvoiceService;
import org.example.service.ProductService;
import java.util.Scanner;

public class ConsoleMenu {
    private final ProductService productService = new ProductService();
    private final CustomerService customerService = new CustomerService();
    private final InvoiceService invoiceService = new InvoiceService();

    public void showMainMenu(Scanner sc) {
        while (true) {
            System.out.println("\n******************** PHONE STORE MANAGEMENT SYSTEM ********************");
            System.out.println("1. Quản lý hệ thống điện thoại");
            System.out.println("2. Quản lý danh sách khách hàng");
            System.out.println("3. Quản lý thông tin mua bán & Doanh thu");
            System.out.println("4. Thoát chương trình");
            System.out.print("Mời bạn chọn chức năng chính (1-4): ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1": showProductMenu(sc); break;
                case "2": showCustomerMenu(sc); break;
                case "3": showInvoiceMenu(sc); break;
                case "4":
                    System.out.println("👋 Cảm ơn bạn đã sử dụng phần mềm. Tạm biệt!");
                    System.exit(0);
                default:
                    System.out.println("❌ Lỗi: Lựa chọn không hợp lệ! Vui lòng nhập từ 1 đến 4.");
            }
        }
    }

    private void showProductMenu(Scanner sc) {
        while (true) {
            System.out.println("\n-------------------- QUẢN LÝ ĐIỆN THOẠI --------------------");
            System.out.println("1. Hiển thị danh sách điện thoại");
            System.out.println("2. Thêm mới sản phẩm điện thoại");
            System.out.println("3. Cập nhật thông tin điện thoại (Trừ ID)");
            System.out.println("4. Xóa sản phẩm điện thoại");
            System.out.println("5. Tìm kiếm điện thoại theo Brand (Nhãn hàng gần đúng)");
            System.out.println("6. Tìm kiếm điện thoại theo Price range (Khoảng giá)");
            System.out.println("7. Tìm kiếm điện thoại theo tên + Stock availability (Còn hàng)");
            System.out.println("8. Quay lại Menu chính");
            System.out.print("Nhập lựa chọn của bạn (1-8): ");

            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1": productService.showAll(); break;
                    case "2": productService.addProduct(sc); break;
                    case "3": productService.editProduct(sc); break;
                    case "4": productService.removeProduct(sc); break;
                    case "5": productService.searchBrand(sc); break;
                    case "6": productService.searchPrice(sc); break;
                    case "7": productService.searchNameStock(sc); break;
                    case "8": return; // Thoát vòng lặp để quay về menu cha
                    default: System.out.println("❌ Lỗi: Lựa chọn không nằm trong danh mục từ 1-8!");
                }
            } catch (Exception e) {
                System.out.println("❌ Lỗi hệ thống hoặc nhập dữ liệu không hợp lệ: " + e.getMessage());
            }
        }
    }

    private void showCustomerMenu(Scanner sc) {
        while (true) {
            System.out.println("\n-------------------- QUẢN LÝ KHÁCH HÀNG --------------------");
            System.out.println("1. Hiển thị danh sách khách hàng");
            System.out.println("2. Thêm mới khách hàng");
            System.out.println("3. Cập nhật thông tin khách hàng (Trừ ID)");
            System.out.println("4. Xóa khách hàng");
            System.out.println("5. Quay lại Menu chính");
            System.out.print("Nhập lựa chọn của bạn (1-5): ");

            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1": customerService.showAll(); break;
                    case "2": customerService.addCustomer(sc); break;
                    case "3": customerService.editCustomer(sc); break;
                    case "4": customerService.removeCustomer(sc); break;
                    case "5": return;
                    default: System.out.println("❌ Lỗi: Lựa chọn không nằm trong danh mục từ 1-5!");
                }
            } catch (Exception e) {
                System.out.println("❌ Lỗi xử lý: " + e.getMessage());
            }
        }
    }

    private void showInvoiceMenu(Scanner sc) {
        while (true) {
            System.out.println("\n-------------------- QUẢN LÝ MUA BÁN & DOANH THU --------------------");
            System.out.println("1. Lập hóa đơn đơn hàng mới (Auto trừ kho)");
            System.out.println("2. Xem toàn bộ lịch sử danh sách hóa đơn");
            System.out.println("3. Tìm kiếm hóa đơn (Theo Tên khách hàng / Ngày tháng)");
            System.out.println("4. Xem thống kê doanh thu (Báo cáo Ngày / Tháng / Năm)");
            System.out.println("5. Quay lại Menu chính");
            System.out.print("Nhập lựa chọn của bạn (1-5): ");

            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1": invoiceService.createNewInvoice(sc); break;
                    case "2": invoiceService.showAll(); break;
                    case "3": invoiceService.searchInvoice(sc); break;
                    case "4": invoiceService.viewDashboard(); break;
                    case "5": return;
                    default: System.out.println("❌ Lỗi: Lựa chọn không hợp lệ!");
                }
            } catch (Exception e) {
                System.out.println("❌ Lỗi mua bán: " + e.getMessage());
            }
        }
    }
}
