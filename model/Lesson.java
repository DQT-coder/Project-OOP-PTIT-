package model;

public abstract class Lesson {
    private String lessonId;
    private String title;
    private int duration;

    public Lesson(String lessonId, String title, int duration) {
        this.lessonId = lessonId;
        this.title = title;
        this.duration = duration;
    }

    public abstract void renderContent();

    public abstract String getLessonType();

    public abstract String getResourceInfo();

    public String getLessonId() {
        return lessonId;
    }

    public String getTitle() {
        return title;
    }

    public int getDuration() {
        return duration;
    }

    public String getLessonDetails() {
        String resource = getResourceInfo();
        String base = "[" + lessonId + "] " + title + " (" + duration + " phút)";
        if (resource == null || resource.isBlank()) {
            return base;
        }
        return base + " - Nội dung/URL: " + resource.trim();
    }
}
