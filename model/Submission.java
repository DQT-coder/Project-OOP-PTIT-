package model;

import exception.InvalidScoreException;

public class Submission {
    public static final double MIN_SCORE = 0.0;
    public static final double MAX_SCORE = 10.0;

    private String submissionId;
    private Student student;
    private Assignment assignment;
    private double score;
    private String feedback;
    private String content;
    private SubmissionStatus status;

    public Submission(String submissionId, Student student, Assignment assignment, String content) {
        this.submissionId = submissionId;
        this.student = student;
        this.assignment = assignment;
        this.content = content;
        this.score = 0.0;
        this.feedback = "Chưa có nhận xét";
        this.status = SubmissionStatus.SUBMITTED;
    }

    public String getSubmissionDetails() {
        String scoreStr = (status == SubmissionStatus.GRADED) ? String.valueOf(score) : "Chưa chấm";
        return "Mã bài nộp: " + submissionId + " | Bài tập: " + assignment.getTitle() +
               " | Trạng thái: " + status + " | Điểm: " + scoreStr + " | Nhận xét: " + feedback;
    }

    public void setScore(double score) throws InvalidScoreException {
        if (score < MIN_SCORE || score > MAX_SCORE) {
            throw new InvalidScoreException("Điểm số không hợp lệ (" + score + "). Điểm phải nằm trong khoảng từ 0.0 đến 10.0!");
        }
        this.score = score;
        this.status = SubmissionStatus.GRADED;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public Student getStudent() { return student; }
    public Assignment getAssignment() { return assignment; }

    public String getSubmissionId() { return submissionId; }
    public double getScore() { return score; }
    public String getFeedback() { return feedback; }
    public String getContent() { return content; }
    public SubmissionStatus getStatus() { return status; }

    @Override
    public String toString() {
        return submissionId + " - SV: " + student.getFullName() + " (" + assignment.getTitle() + ")";
    }
}