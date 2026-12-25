package service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import model.*;

// import pattern.*;
// import exception.*;
// Áp dụng Singleton Pattern đảm bảo toàn bộ các màn hình GUI dùng chung 1 kho dữ liệu
public class LMSDataManager {
    private static LMSDataManager instance;

    private List<User> users;
    private List<Course> courses;
    private List<Submission> submissions;
    private List<String> systemLogs;

    private Admin currentAdmin;
    private Lecturer currentLecturer;
    private Student currentStudent;

    private LMSDataManager() {
        users = new ArrayList<>();
        courses = new ArrayList<>();
        submissions = new ArrayList<>();
        systemLogs = new ArrayList<>();
        initSampleData();
    }

    public static LMSDataManager getInstance() {
        if (instance == null) {
            instance = new LMSDataManager();
        }
        return instance;
    }

    // Khởi tạo sẵn dữ liệu mẫu để khi mở GUI lên đã có dữ liệu trực quan
    private void initSampleData() {
        currentAdmin = new Admin("U01", "admin_sys", "123456", "Nguyễn Quản Trị", "admin@lms.edu.vn");
        users.add(currentAdmin);

        // 2. Thông tin mẫu cho 1 Giảng viên
        currentLecturer = new Lecturer(
                "L01", "gv_viet", "123456",
                "Phạm Hoàng Việt", "vietph@ptit.edu.vn", "Công nghệ Thông tin 1");
        users.add(currentLecturer);

        // 3. Thông tin mẫu cho 3 Sinh viên
        Student sv1 = new Student("S01", "sv_khoa", "123456", "Bùi Anh Khoa", "khoa.ba@stu.ptit.edu.vn");
        Student sv2 = new Student("S02", "sv_duc", "123456", "Phạm Ngọc Minh Đức", "duc.pnm@stu.ptit.edu.vn");
        Student sv3 = new Student("S03", "sv_huy", "123456", "Trần Quang Huy", "huy.tq@stu.ptit.edu.vn");
        Student sv4 = new Student("S04", "sv_toan", "123456", "Dương Quý Toàn", "toan.dq@stu.ptit.edu.vn");

        currentStudent = sv1;
        users.add(sv1);
        users.add(sv2);
        users.add(sv3);
        users.add(sv4);

        Course oopCourse = new Course("INT1332_CLC", "Lập trình hướng đối tượng");
        oopCourse.setStatus(CourseStatus.OPEN);

        courses.add(oopCourse);
        currentLecturer.getListAssignedCourses().add(oopCourse);
        addLog("Hệ thống khởi động thành công.");
    }

    public void addLog(String log) {
        systemLogs.add("[" + new java.text.SimpleDateFormat("HH:mm:ss").format(new Date()) + "] " + log);
    }

    public List<User> getUsers() {
        return users;
    }

    public List<Course> getCourses() {
        return courses;
    }

    public List<Submission> getSubmissions() {
        return submissions;
    }

    public List<String> getSystemLogs() {
        return systemLogs;
    }

    public Admin getCurrentAdmin() {
        return currentAdmin;
    }

    public Lecturer getCurrentLecturer() {
        return currentLecturer;
    }

    public Student getCurrentStudent() {
        return currentStudent;
    }

    public void setCurrentAdmin(Admin admin) {
        this.currentAdmin = admin;
    }

    public void setCurrentLecturer(Lecturer lecturer) {
        this.currentLecturer = lecturer;
    }

    public void setCurrentStudent(Student student) {
        this.currentStudent = student;
    }

    // Hàm xóa tài khoản và dọn dẹp dữ liệu liên kết
    public boolean deleteUserById(String userId) {
        User target = null;
        for (User u : users) {
            if (u.getUserId().equalsIgnoreCase(userId)) {
                target = u;
                break;
            }
        }
        if (target == null)
            return false;

        // Không cho phép xóa tài khoản đang đăng nhập trực tiếp ở cổng tương ứng nếu
        // chỉ còn 1 người
        if (target == currentAdmin) {
            return false;
        }

        // Nếu xóa Sinh viên: gỡ khỏi danh sách lớp học, hủy đăng ký Observer và xóa bài
        // nộp liên quan
        if (target instanceof Student) {
            Student st = (Student) target;
            for (Course c : courses) {
                c.getEnrolledStudents().remove(st);
                c.getNotificationSubject().removeObserver(st);
            }
            submissions.removeIf(sub -> sub.getStudent() == st);
        }

        users.remove(target);

        // Nếu tài khoản vừa xóa đang được gán làm currentStudent / currentLecturer thì
        // chuyển sang người khác
        if (target == currentStudent) {
            currentStudent = null;
            for (User u : users) {
                if (u instanceof Student) {
                    currentStudent = (Student) u;
                    break;
                }
            }
        }
        if (target == currentLecturer) {
            currentLecturer = null;
            for (User u : users) {
                if (u instanceof Lecturer) {
                    currentLecturer = (Lecturer) u;
                    break;
                }
            }
        }

        addLog("Admin đã xóa tài khoản: " + target.getUsername() + " (" + target.getFullName() + ")");
        return true;
    }
}
