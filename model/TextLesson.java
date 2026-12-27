package model;

public class TextLesson extends Lesson {
    private String url;

    public TextLesson(String lessonId, String title, int duration, String url) {
        super(lessonId, title, duration);
        this.url = url;
    }

    @Override
    public void renderContent() {
        System.out.println("Đang hiển thị tài liệu văn bản: " + url);
    }

    @Override
    public String getLessonType() {
        return "TEXT";
    }

    @Override
    public String getResourceInfo() {
        return url;
    }
}