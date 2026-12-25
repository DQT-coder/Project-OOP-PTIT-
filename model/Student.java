package model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import exception.LateSubmissionException;
import pattern.NotificationObserver;

public class Student extends User implements NotificationObserver {
    private List<Course> enrolledCourses;
    private List<Submission> gradesList;
    private List<String> notifications; // Lưu danh sách thông báo hiển thị lên JList

    public Student(String userId, String username, String password, String fullName, String email) {
        super(userId, username, password, fullName, email);
        this.enrolledCourses = new ArrayList<>();
        this.gradesList = new ArrayList<>();
        this.notifications = new ArrayList<>();
        setRole("STUDENT");
    }

    // Các phương thức chuẩn theo sơ đồ UML
    public void enrollCourse() {}
    public void submitAssignment() {}

    // Các phương thức Overloading xử lý nghiệp vụ thực tế
    public boolean enrollCourse(Course course) {
        if (course.getStatus() != CourseStatus.OPEN) {
            return false;
        }
        if (!enrolledCourses.contains(course)) {
            enrolledCourses.add(course);
            course.enrollStudent(this);
            return true;
        }
        return false;
    }

    public Submission submitAssignment(Assignment assignment, String content) throws LateSubmissionException {
        Date now = new Date();
        if (now.after(assignment.getDueDate())) {
            throw new LateSubmissionException("Nộp bài thất bại! Đã quá hạn nộp bài tập '"
                    + assignment.getTitle() + "' (Hạn chót: " + assignment.getDueDate() + ").");
        }
        String subId = "SUB-" + (gradesList.size() + 1);
        Submission submission = new Submission(subId, this, assignment, content);
        this.gradesList.add(submission);
        System.out.println("Sinh viên " + getFullName() + " đã nộp bài thành công cho: " + assignment.getTitle());
        return submission;
    }

    public void viewGrades() {
        System.out.println("--- BẢNG ĐIỂM CÁ NHÂN: " + getFullName() + " ---");
        if (gradesList.isEmpty()) {
            System.out.println("Chưa có bài nộp nào.");
            return;
        }
        for (Submission sub : gradesList) {
            System.out.println(sub.getSubmissionDetails());
        }
    }

    @Override
    public void update(String message) {
        // Lưu thông báo vào List để màn hình GUI Sinh viên hiển thị
        this.notifications.add("[" + getFullName() + "] " + message);
    }

    // Các Getter phục vụ đổ dữ liệu lên bảng GUI
    public List<Course> getEnrolledCourses() { return enrolledCourses; }
    public List<Submission> getGradesList() { return gradesList; }
    public List<String> getNotifications() { return notifications; }

    @Override
    public void displayDashboard() {
        System.out.println("=== CỔNG SINH VIÊN: " + getFullName() + " (Số môn đã ĐK: " + enrolledCourses.size() + ") ===");
    }
}


