package model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class QuizAssignment extends Assignment {
    private List<String> questions;

    public QuizAssignment(String assignmentId, String title, Date dueDate) {
        super(assignmentId, title, dueDate);
        this.questions = new ArrayList<>();
    }

    public void addQuestion(String question) {
        this.questions.add(question);
    }
    @Override
    public void displayDetails() {}
    @Override
    public String getAssignmentType() { return "QUIZ"; }
}