package model;

public class VideoLesson extends Lesson {
    private String url;

    public VideoLesson(String lessonId, String title, int duration, String url) {
        super(lessonId, title, duration);
        this.url = url;
    }

    @Override
    public void renderContent() {
        System.out.println("Đang phát bài giảng Video từ đường dẫn: " + url);
    }

    @Override
    public String getLessonType() {
        return "VIDEO";
    }

    @Override
    public String getResourceInfo() {
        return url;
    }
}