package org.example.service;

import org.example.dao.ProductDAO;
import org.example.model.Product;
import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class ProductService {
    private final ProductDAO productDAO = new ProductDAO();

    public void showAll() {
        List<Product> list = productDAO.getAll();
        if (list.isEmpty()) System.out.println("Danh sách trống.");
        else list.forEach(System.out::println);
    }

    public void addProduct(Scanner sc) {
        System.out.println("\n-- Thêm sản phẩm mới --");
        System.out.print("Nhập tên điện thoại: ");
        String name = sc.nextLine().trim();
        System.out.print("Nhập nhãn hàng (Brand): ");
        String brand = sc.nextLine().trim();

        BigDecimal price = getValidBigDecimal(sc, "Nhập giá bán (>=0): ");
        int stock = getValidInt(sc, "Nhập số lượng tồn kho (>=0): ");

        Product p = new Product(0, name, brand, price, stock);
        if (productDAO.insert(p)) System.out.println("🎉 Thêm sản phẩm thành công!");
        else System.out.println("❌ Thêm sản phẩm thất bại (Lỗi dữ liệu)!");
    }

    public void editProduct(Scanner sc) {
        System.out.print("Nhập mã sản phẩm cần sửa: ");
        int id = Integer.parseInt(sc.nextLine());
        Product existing = productDAO.getById(id);
        if (existing == null) {
            System.out.println("❌ Không tìm thấy mã sản phẩm phù hợp!");
            return;
        }
        System.out.println("Thông tin cũ: " + existing);
        System.out.print("Nhập tên mới (Bỏ trống nếu giữ nguyên): ");
        String name = sc.nextLine().trim();
        if(!name.isEmpty()) existing.setName(name);

        System.out.print("Nhập hãng mới (Bỏ trống nếu giữ nguyên): ");
        String brand = sc.nextLine().trim();
        if(!brand.isEmpty()) existing.setBrand(brand);

        System.out.print("Thay đổi giá? (1: Có, 0: Giữ nguyên): ");
        if("1".equals(sc.nextLine().trim())) {
            existing.setPrice(getValidBigDecimal(sc, "Nhập giá mới: "));
        }

        System.out.print("Thay đổi lượng kho? (1: Có, 0: Giữ nguyên): ");
        if("1".equals(sc.nextLine().trim())) {
            existing.setStock(getValidInt(sc, "Nhập số lượng kho mới: "));
        }

        if (productDAO.update(existing)) System.out.println("🎉 Cập nhật thành công!");
        else System.out.println("❌ Cập nhật thất bại!");
    }

    public void removeProduct(Scanner sc) {
        System.out.print("Nhập mã sản phẩm muốn xóa: ");
        int id = Integer.parseInt(sc.nextLine());
        Product existing = productDAO.getById(id);
        if (existing == null) {
            System.out.println("❌ Mã sản phẩm không tồn tại.");
            return;
        }
        System.out.print("Bạn chắc chắn muốn xóa '" + existing.getName() + "'? (C/K): ");
        if (sc.nextLine().trim().equalsIgnoreCase("C")) {
            if (productDAO.delete(id)) System.out.println("🎉 Đã xóa sản phẩm thành công!");
            else System.out.println("❌ Không thể xóa (Sản phẩm này đã có trong hóa đơn cũ)!");
        } else {
            System.out.println("Đã hủy thao tác xóa.");
        }
    }

    public void searchBrand(Scanner sc) {
        System.out.print("Nhập nhãn hàng cần tìm: ");
        productDAO.searchByBrand(sc.nextLine().trim()).forEach(System.out::println);
    }

    public void searchPrice(Scanner sc) {
        System.out.print("Nhập giá thấp nhất: ");
        double min = Double.parseDouble(sc.nextLine());
        System.out.print("Nhập giá cao nhất: ");
        double max = Double.parseDouble(sc.nextLine());
        productDAO.searchByPriceRange(min, max).forEach(System.out::println);
    }

    public void searchNameStock(Scanner sc) {
        System.out.print("Nhập từ khóa tên sản phẩm: ");
        productDAO.searchByNameAndStock(sc.nextLine().trim()).forEach(System.out::println);
    }

    private BigDecimal getValidBigDecimal(Scanner sc, String msg) {
        while (true) {
            try {
                System.out.print(msg);
                BigDecimal val = new BigDecimal(sc.nextLine());
                if (val.compareTo(BigDecimal.ZERO) >= 0) return val;
                System.out.println("Giá trị không được âm!");
            } catch (Exception e) { System.out.println("Sai định dạng số!"); }
        }
    }

    private int getValidInt(Scanner sc, String msg) {
        while (true) {
            try {
                System.out.print(msg);
                int val = Integer.parseInt(sc.nextLine());
                if (val >= 0) return val;
                System.out.println("Số lượng không được âm!");
            } catch (Exception e) { System.out.println("Phải nhập số nguyên!"); }
        }
    }
}
