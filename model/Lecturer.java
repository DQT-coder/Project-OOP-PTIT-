package model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import exception.InvalidDueDateException;
import exception.InvalidScoreException;
import pattern.LessonFactory;
import pattern.AssignmentFactory;

public class Lecturer extends User {
    private String department;
    private List<Course> listAssignedCourses;

    public Lecturer(String userId, String username, String password, String fullName, String email, String department) {
        super(userId, username, password, fullName, email);
        this.department = department;
        this.listAssignedCourses = new ArrayList<>();
        setRole("LECTURER");
    }

    // Các phương thức chuẩn theo sơ đồ UML
    public void createCourse() {
        System.out.println("[Lecturer] Khởi tạo quy trình tạo khóa học mới.");
    }

    public void createLesson() {
        System.out.println("[Lecturer] Khởi tạo quy trình soạn bài học mới.");
    }

    public void createAssignment() {
        System.out.println("[Lecturer] Khởi tạo quy trình giao bài tập mới.");
    }

    public void gradeSubmission() {
        System.out.println("[Lecturer] Mở danh sách bài nộp để chấm điểm.");
    }

    // Các phương thức Overloading thực thi nghiệp vụ với Collections, Factory và
    // Exception
    public Course createCourse(String courseId, String title) {
        Course newCourse = new Course(courseId, title);
        newCourse.setStatus(CourseStatus.OPEN);
        this.listAssignedCourses.add(newCourse);
        System.out.println("Lecturer " + getFullName() + " đã tạo khóa học: " + title);
        return newCourse;
    }

    public void createLesson(Course course, String type, String title, String contentUrl) {
        Lesson lesson = LessonFactory.createLesson(type, title, contentUrl);
        if (lesson != null) {
            course.addLesson(lesson);
        }
    }

    public Assignment createAssignment(Course course, String type, String title, Date dueDate)
            throws InvalidDueDateException {
        Assignment assignment = AssignmentFactory.createAssignment(type, title, dueDate);
        if (assignment != null) {
            course.addAssignment(assignment);
        }
        return assignment;
    }

    public void gradeSubmission(Course course, Submission submission, double score, String feedback)
            throws InvalidScoreException {
        submission.setScore(score);
        submission.setFeedback(feedback);
        // Kích hoạt Observer gửi thông báo điểm mới tới sinh viên
        course.getNotificationSubject().notifyObservers(
                "Giảng viên " + getFullName() + " đã chấm điểm bài tập '" +
                        submission.getAssignment().getTitle() + "' của SV " +
                        submission.getStudent().getFullName() + " -> Điểm: " + score);
    }

    public List<Course> getListAssignedCourses() {
        return listAssignedCourses;
    }

    @Override
    public void displayDashboard() {
        System.out.println("=== CỔNG GIẢNG VIÊN: " + getFullName() + " (Khoa: " + department + ") ===");
    }
}
