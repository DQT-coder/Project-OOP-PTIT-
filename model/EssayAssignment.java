package model;

import java.util.Date;

public class EssayAssignment extends Assignment {

    public EssayAssignment(String assignmentId, String title, Date dueDate) {
        super(assignmentId, title, dueDate);
    }

    @Override
    public void displayDetails() {
    }

    @Override
    public String getAssignmentType() {
        return "ESSAY";
    }
}