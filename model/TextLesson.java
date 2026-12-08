package model;

public class TextLesson extends Lesson {
    private String content;

    public TextLesson(String lessonId, String title, int duration, String content) {
        super(lessonId, title, duration);
        this.content = content;
    }

    @Override
    public void renderContent() {
        System.out.println("Đang hiển thị tài liệu văn bản: " + content);
    }
    @Override
    public String getLessonType() {
        return "TEXT";
    }
    @Override
    public String getResourceInfo() {
        return content;
    }
}