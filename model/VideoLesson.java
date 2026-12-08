package model;

public class VideoLesson extends Lesson {
    private String videoUrl;

    public VideoLesson(String lessonId, String title, int duration, String videoUrl) {
        super(lessonId, title, duration);
        this.videoUrl = videoUrl;
    }

    @Override
    public void renderContent() {
        System.out.println("Đang phát bài giảng Video từ đường dẫn: " + videoUrl);
    }
    @Override
    public String getLessonType() {
        return "VIDEO";
    }
    @Override
    public String getResourceInfo() {
        return videoUrl;
    }
}