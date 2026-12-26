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
            // quiz.addQuestion("Câu 1: Đâu không phải là 1 trong 4 tính chất của OOP? (A.
            // Đóng gói | B. Kế thừa | C. Đa hình | D. Sao chép)");
            // quiz.addQuestion("Câu 2: Từ khóa nào dùng để kế thừa một lớp trong Java? (A.
            // implements | B. extends | C. super | D. this)");
            // quiz.addQuestion("Câu 3: Mẫu thiết kế nào giúp phát thông báo tự động? (A.
            // Factory | B. Singleton | C. Observer | D. Adapter)");
            return quiz;
        } else if (type.equalsIgnoreCase("ESSAY")) {
            return new EssayAssignment(id, title, dueDate, 1500);
        } else {
            throw new IllegalArgumentException("Loại bài tập không hợp lệ: " + type);
        }
    }
}