package model;

import java.util.ArrayList;
import java.util.List;
import pattern.NotificationSubject;
//import pattern.NotificationObserver;

public class Course {
    private String courseId;
    private String title;
    private CourseStatus status;
    private List<Lesson> lessons;
    private List<Assignment> assignments;
    private List<Student> enrolledStudents;
    private NotificationSubject notificationSubject;

    public Course(String courseId, String title) {
        this.courseId = courseId;
        this.title = title;
        this.status = CourseStatus.DRAFT;
        this.lessons = new ArrayList<>();
        this.assignments = new ArrayList<>();
        this.enrolledStudents = new ArrayList<>();
        this.notificationSubject = new NotificationSubject();
    }

    public void addLesson(Lesson lesson) {
        this.lessons.add(lesson);
        this.notificationSubject
                .notifyObservers("Khóa học '" + title + "' vừa có bài học mới: " + lesson.getLessonDetails());
    }

    public void addAssignment(Assignment assignment) {
        this.assignments.add(assignment);
        this.notificationSubject
                .notifyObservers("Khóa học '" + title + "' vừa giao bài tập mới: " + assignment.getTitle());
    }

    public void enrollStudent(Student student) {
        if (!enrolledStudents.contains(student)) {
            this.enrolledStudents.add(student);
            this.notificationSubject.registerObserver(student);
        }
    }

    public String getCourseId() {
        return courseId;
    }

    public String getTitle() {
        return title;
    }

    public CourseStatus getStatus() {
        return status;
    }

    public void setStatus(CourseStatus status) {
        this.status = status;
    }

    public NotificationSubject getNotificationSubject() {
        return notificationSubject;
    }

    public List<Lesson> getLessons() {
        return lessons;
    }

    public List<Assignment> getAssignments() {
        return assignments;
    }

    public List<Student> getEnrolledStudents() {
        return enrolledStudents;
    }

    @Override
    public String toString() {
        return courseId + " - " + title; // Hiển thị trên JComboBox
    }
}
