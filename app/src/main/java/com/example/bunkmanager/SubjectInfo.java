package com.example.bunkmanager;

public class SubjectInfo {
    private String subjectName;
    private Double attendancePercentage;
    private int requiredPercentage;
    private int total;
    private int attended;
    private String subjectId;

//    empty constructor for firebase
    public SubjectInfo(){

    }

    public SubjectInfo(String subjectId,String subjectName,int requiredPercentage,Double attendancePercentage,int total,int attended){
        this.subjectId=subjectId;
        this.subjectName=subjectName;
        this.attendancePercentage=attendancePercentage;
        this.requiredPercentage=requiredPercentage;
        this.total=total;
        this.attended=attended;

    }

    public String getSubjectName() {
        return subjectName;
    }
    public int getRequiredPercentage() {
        return requiredPercentage;
    }
    public Double getAttendancePercentage() {
        return attendancePercentage;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }
    public void setAttendancePercentage(Double attendancePercentage) {
        this.attendancePercentage = attendancePercentage;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public String getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(String subjectId) {
        this.subjectId = subjectId;
    }

    public int getAttended() {
        return attended;
    }

    public void setAttended(int attended) {
        this.attended = attended;
    }

    public void setRequiredPercentage(int requiredPercentage) {
        this.requiredPercentage = requiredPercentage;
    }
}
