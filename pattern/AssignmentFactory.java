package pattern;

import model.Assignment;
import model.EssayAssignment;
import model.QuizAssignment;
import java.util.Date;
import exception.InvalidDueDateException;

public class AssignmentFactory {
    private static int counter = 1;

    public static Assignment createAssignment(String type, String title, Date dueDate) throws InvalidDueDateException {
        String id = "ASN-0" + (counter++);
        Date now = new Date();
        if (now.after(dueDate)) {
            throw new InvalidDueDateException("Bạn không thể đặt hạn bài tập là ngày một ngày đã qua!");
        }
        if (type.equalsIgnoreCase("QUIZ")) {
            QuizAssignment quiz = new QuizAssignment(id, title, dueDate);
            return quiz;
        } else if (type.equalsIgnoreCase("ESSAY")) {
            return new EssayAssignment(id, title, dueDate);
        } else {
            throw new IllegalArgumentException("Loại bài tập không hợp lệ: " + type);
        }
    }
}