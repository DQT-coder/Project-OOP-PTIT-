package model;

import java.util.Date;

public class EssayAssignment extends Assignment {
    // private int wordLimit;

    public EssayAssignment(String assignmentId, String title, Date dueDate, int wordLimit) {
        super(assignmentId, title, dueDate);
        // this.wordLimit = wordLimit;
    }

    @Override
    public void displayDetails() {
    }

    @Override
    public String getAssignmentType() {
        return "ESSAY";
    }
}