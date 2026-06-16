package org.example.service;

import org.example.dao.CustomerDAO;
import org.example.model.Customer;
import java.util.List;
import java.util.Scanner;

public class CustomerService {
    private final CustomerDAO customerDAO = new CustomerDAO();

    public void showAll() {
        List<Customer> list = customerDAO.getAll();
        if (list.isEmpty()) System.out.println("Chưa có khách hàng nào.");
        else list.forEach(System.out::println);
    }

    public void addCustomer(Scanner sc) {
        System.out.println("\n-- Thêm khách hàng mới --");
        System.out.print("Nhập tên khách hàng: ");
        String name = sc.nextLine().trim();
        System.out.print("Nhập số điện thoại: ");
        String phone = sc.nextLine().trim();
        System.out.print("Nhập Email: ");
        String email = sc.nextLine().trim();
        System.out.print("Nhập địa chỉ: ");
        String address = sc.nextLine().trim();

        Customer c = new Customer(0, name, phone, email, address);
        if (customerDAO.insert(c)) System.out.println("🎉 Thêm khách hàng thành công!");
        else System.out.println("❌ Thất bại (Trùng lặp Email hoặc lỗi dữ liệu)!");
    }

    public void editCustomer(Scanner sc) {
        System.out.print("Nhập mã khách hàng cần sửa: ");
        int id = Integer.parseInt(sc.nextLine());
        Customer existing = customerDAO.getById(id);
        if (existing == null) {
            System.out.println("❌ Không tìm thấy mã ID khách hàng phù hợp!");
            return;
        }
        System.out.println("Thông tin cũ: " + existing);
        System.out.print("Tên mới (Bỏ trống nếu giữ nguyên): ");
        String name = sc.nextLine().trim(); if(!name.isEmpty()) existing.setName(name);
        System.out.print("SĐT mới (Bỏ trống nếu giữ nguyên): ");
        String phone = sc.nextLine().trim(); if(!phone.isEmpty()) existing.setPhone(phone);
        System.out.print("Email mới (Bỏ trống nếu giữ nguyên): ");
        String email = sc.nextLine().trim(); if(!email.isEmpty()) existing.setEmail(email);
        System.out.print("Địa chỉ mới (Bỏ trống nếu giữ nguyên): ");
        String addr = sc.nextLine().trim(); if(!addr.isEmpty()) existing.setAddress(addr);

        if (customerDAO.update(existing)) System.out.println("🎉 Cập nhật thành công!");
        else System.out.println("❌ Cập nhật thất bại!");
    }

    public void removeCustomer(Scanner sc) {
        System.out.print("Nhập mã khách hàng muốn xóa: ");
        int id = Integer.parseInt(sc.nextLine());
        Customer existing = customerDAO.getById(id);
        if (existing == null) {
            System.out.println("❌ Mã khách hàng không tồn tại.");
            return;
        }
        System.out.print("Bạn chắc chắn muốn xóa khách hàng này? (C/K): ");
        if (sc.nextLine().trim().equalsIgnoreCase("C")) {
            if (customerDAO.delete(id)) System.out.println("🎉 Đã xóa khách hàng!");
            else System.out.println("❌ Không thể xóa (Khách hàng đã có lịch sử đơn hàng)!");
        }
    }
}