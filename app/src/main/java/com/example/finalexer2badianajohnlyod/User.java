package com.example.finalexer2badianajohnlyod;

public class User {
    private String uid;
    private String fullName;
    private String email;
    private String studentId;
    private String course;
    private String section;

    public User() {}

    public User(String uid, String fullName, String email,
                String studentId, String course, String section) {
        this.uid       = uid;
        this.fullName  = fullName;
        this.email     = email;
        this.studentId = studentId;
        this.course    = course;
        this.section   = section;
    }

    public String getUid()       { return uid; }
    public String getFullName()  { return fullName; }
    public String getEmail()     { return email; }
    public String getStudentId() { return studentId; }
    public String getCourse()    { return course; }
    public String getSection()   { return section; }

    public void setUid(String uid)             { this.uid = uid; }
    public void setFullName(String fullName)   { this.fullName = fullName; }
    public void setEmail(String email)         { this.email = email; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public void setCourse(String course)       { this.course = course; }
    public void setSection(String section)     { this.section = section; }
}