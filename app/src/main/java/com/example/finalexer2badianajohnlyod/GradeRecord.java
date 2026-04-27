package com.example.finalexer2badianajohnlyod;

public class GradeRecord {
    private String studentId;
    private String studentName;
    private String semester;
    private double prelimGrade;
    private double midtermGrade;
    private double finalsGrade;
    private double finalGrade;
    private double pointEquivalent;
    private String descriptiveGrade;
    private String description;
    private String validation;
    private String timestamp;

    public GradeRecord() {}

    public GradeRecord(String studentId, String studentName, String semester,
                       double prelimGrade, double midtermGrade, double finalsGrade,
                       double finalGrade, double pointEquivalent,
                       String descriptiveGrade, String description,
                       String validation, String timestamp) {
        this.studentId       = studentId;
        this.studentName     = studentName;
        this.semester        = semester;
        this.prelimGrade     = prelimGrade;
        this.midtermGrade    = midtermGrade;
        this.finalsGrade     = finalsGrade;
        this.finalGrade      = finalGrade;
        this.pointEquivalent = pointEquivalent;
        this.descriptiveGrade = descriptiveGrade;
        this.description     = description;
        this.validation      = validation;
        this.timestamp       = timestamp;
    }

    public String getStudentId()        { return studentId; }
    public String getStudentName()      { return studentName; }
    public String getSemester()         { return semester; }
    public double getPrelimGrade()      { return prelimGrade; }
    public double getMidtermGrade()     { return midtermGrade; }
    public double getFinalsGrade()      { return finalsGrade; }
    public double getFinalGrade()       { return finalGrade; }
    public double getPointEquivalent()  { return pointEquivalent; }
    public String getDescriptiveGrade() { return descriptiveGrade; }
    public String getDescription()      { return description; }
    public String getValidation()       { return validation; }
    public String getTimestamp()        { return timestamp; }

    public void setStudentId(String studentId)             { this.studentId = studentId; }
    public void setStudentName(String studentName)         { this.studentName = studentName; }
    public void setSemester(String semester)               { this.semester = semester; }
    public void setPrelimGrade(double prelimGrade)         { this.prelimGrade = prelimGrade; }
    public void setMidtermGrade(double midtermGrade)       { this.midtermGrade = midtermGrade; }
    public void setFinalsGrade(double finalsGrade)         { this.finalsGrade = finalsGrade; }
    public void setFinalGrade(double finalGrade)           { this.finalGrade = finalGrade; }
    public void setPointEquivalent(double pointEquivalent) { this.pointEquivalent = pointEquivalent; }
    public void setDescriptiveGrade(String descriptiveGrade) { this.descriptiveGrade = descriptiveGrade; }
    public void setDescription(String description)         { this.description = description; }
    public void setValidation(String validation)           { this.validation = validation; }
    public void setTimestamp(String timestamp)             { this.timestamp = timestamp; }
}