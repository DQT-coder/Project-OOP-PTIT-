package pattern;

import model.InteractiveLesson;
import model.Lesson;
import model.TextLesson;
import model.VideoLesson;

public class LessonFactory {
    private static int counter = 1;

    public static Lesson createLesson(String type, String title, String contentUrl) {
        String id = "LES-0" + (counter++);
        if (type.equalsIgnoreCase("VIDEO")) {
            return new VideoLesson(id, title, 45, contentUrl);
        } else if (type.equalsIgnoreCase("TEXT")) {
            return new TextLesson(id, title, 30, contentUrl);
        } else if (type.equalsIgnoreCase("INTERACTIVE")) {
            return new InteractiveLesson(id, title, 60, contentUrl);
        } else {
            throw new IllegalArgumentException("Loại bài học không hợp lệ: " + type);
        }
    }
}