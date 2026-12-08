package model;

public class InteractiveLesson extends Lesson {
    private String scormUrl;

    public InteractiveLesson(String lessonId, String title, int duration, String scormUrl) {
        super(lessonId, title, duration);
        this.scormUrl = scormUrl;
    }

    @Override
    public void renderContent() {
        System.out.println("Đang tải học liệu tương tác SCORM tại: " + scormUrl);
    }
    @Override
    public String getLessonType() {
        return "INTERACTIVE";
    }
    @Override
    public String getResourceInfo() {
        return scormUrl;
    }
}