package com.student.model;

public class FacultyAnalytics {
    private String facultyName;
    private String subject;
    private String section;
    private String sectionsHandled;
    private double avgClassGpa;
    private double avgAttendance;
    private double highRiskPercent;
    private String submissionStatus;

    public String getFacultyName() {
        return facultyName;
    }

    public void setFacultyName(String facultyName) {
        this.facultyName = facultyName;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getSection() {
        return section != null ? section : sectionsHandled;
    }

    public void setSection(String section) {
        this.section = section;
    }

    public String getSectionsHandled() {
        return sectionsHandled != null ? sectionsHandled : section;
    }

    public void setSectionsHandled(String sectionsHandled) {
        this.sectionsHandled = sectionsHandled;
        if (this.section == null || this.section.trim().isEmpty()) {
            this.section = sectionsHandled;
        }
    }

    public double getAvgClassGpa() {
        return avgClassGpa;
    }

    public void setAvgClassGpa(double avgClassGpa) {
        this.avgClassGpa = avgClassGpa;
    }

    public double getAvgAttendance() {
        return avgAttendance;
    }

    public void setAvgAttendance(double avgAttendance) {
        this.avgAttendance = avgAttendance;
    }

    public double getHighRiskPercent() {
        return highRiskPercent;
    }

    public void setHighRiskPercent(double highRiskPercent) {
        this.highRiskPercent = highRiskPercent;
    }

    public String getSubmissionStatus() {
        return submissionStatus;
    }

    public void setSubmissionStatus(String submissionStatus) {
        this.submissionStatus = submissionStatus;
    }
}
