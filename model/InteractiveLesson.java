package model;

public class InteractiveLesson extends Lesson {
    private String url;

    public InteractiveLesson(String lessonId, String title, int duration, String url) {
        super(lessonId, title, duration);
        this.url = url;
    }

    @Override
    public void renderContent() {
        System.out.println("Đang tải học liệu tương tác SCORM tại: " + url);
    }

    @Override
    public String getLessonType() {
        return "INTERACTIVE";
    }

    @Override
    public String getResourceInfo() {
        return url;
    }
}