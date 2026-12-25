package model;

public class Admin extends User {
    public Admin(String userId, String username, String password, String fullName, String email) {
        super(userId, username, password, fullName, email);
        setRole("ADMIN");
    }

    public void manageUserAccount() {
        System.out.println("Admin" + getFullName() + " đang thực hiện thêm/sửa/xóa tài khoản người dùng.");
    }

    // Phương thức chuẩn theo sơ đồ UML
    public void assignRole() {
        System.out.println("[Admin] Mở chức năng phân quyền hệ thống.");
    }
    
    // Nạp chồng phương thức (Overloading) phục vụ truyền tham số thực tế
    public void assignRole(User user, String roleName) {
        user.setRole(roleName); // Cập nhật quyền thực tế vào đối tượng model.User
        System.out.println("[Admin] Đã gán quyền '" + roleName + "' cho tài khoản: " + user.getUsername());
    }

    public void viewSystemLogs() {
        System.out.println("[Admin] Đang trích xuất nhật ký hoạt động hệ thống (System Logs).");
    }

    @Override
    public void displayDashboard() {
        System.out.println("=== CỔNG QUẢN TRỊ ADMIN: " + getFullName() + " ===");
    }
}

