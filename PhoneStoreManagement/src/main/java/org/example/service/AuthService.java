package org.example.service;

import org.example.dao.AdminDAO;
import java.util.Scanner;

public class AuthService {
    private final AdminDAO adminDAO = new AdminDAO();

    public boolean handleLogin(Scanner sc) {
        System.out.println("\n--- ĐĂNG NHẬP HỆ THỐNG QUẢN LÝ ---");
        System.out.print("Nhập Username: ");
        String user = sc.nextLine().trim();
        System.out.print("Nhập Password: ");

        // Vì ứng dụng Console trong một số IDE như IntelliJ không hỗ trợ System.console().readPassword(),
        // chúng ta dùng cách đọc chuỗi thông thường để đảm bảo tính tương thích cao nhất.
        String pass = sc.nextLine().trim();

        if (adminDAO.login(user, pass)) {
            System.out.println("🎉 Đăng nhập thành công! Chào mừng Admin.");
            return true;
        } else {
            System.out.println("❌ Thông tin tài khoản hoặc mật khẩu không chính xác!");
            return false;
        }
    }
}
