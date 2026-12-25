package model;

import java.text.SimpleDateFormat;
// import java.util.ArrayList;
import java.util.Date;
// import java.util.List;

public abstract class Assignment {
    private String assignmentId;
    private String title;
    private Date dueDate;

    public Assignment(String assignmentId, String title, Date dueDate) {
        this.assignmentId = assignmentId;
        this.title = title;
        this.dueDate = dueDate;
    }

    public abstract void displayDetails();

    public abstract String getAssignmentType();

    public String getAssignmentId() {
        return assignmentId;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public String getTitle() {
        return title;
    }

    public String getFormattedDueDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        boolean isExpired = new Date().after(dueDate);
        return sdf.format(dueDate) + (isExpired ? " - Đã quá hạn" : " - Còn hạn");
    }

    @Override
    public String toString() {
        return title + " - Hạn: " + getFormattedDueDate();
    }
}
