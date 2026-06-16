package org.example;


import org.example.service.AuthService;
import org.example.view.ConsoleMenu;
import java.util.Scanner;

public class MainApp {
    private static final AuthService authService = new AuthService();
    private static final ConsoleMenu consoleMenu = new ConsoleMenu();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=======================================================================");
        System.out.println("  KHỞI ĐỘNG HỆ THỐNG PHẦN MỀM QUẢN LÝ CỬA HÀNG ĐIỆN THOẠI CHUYÊN NGHIỆP");
        System.out.println("=======================================================================");

        // Vòng lặp yêu cầu đăng nhập tài khoản Admin có sẵn từ DB trước khi truy cập chương trình
        boolean isAuthenticated = false;
        while (!isAuthenticated) {
            isAuthenticated = authService.handleLogin(scanner);
            if (!isAuthenticated) {
                System.out.print("Bạn có muốn thử đăng nhập lại không? (C/K): ");
                if (!scanner.nextLine().trim().equalsIgnoreCase("C")) {
                    System.out.println("Hệ thống đóng. Tạm biệt!");
                    System.exit(0);
                }
            }
        }

        // Đăng nhập thành công -> Kích hoạt màn hình giao diện Menu điều hướng các tầng
        consoleMenu.showMainMenu(scanner);
    }
}
