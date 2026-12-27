package com.eduerp.app.data.repository;

import com.eduerp.app.data.Models.Notice;
import com.eduerp.app.data.Models.Payment;
import com.eduerp.app.data.Models.Request;
import com.eduerp.app.data.Models.Student;
import com.eduerp.app.data.Models.Task;

import java.util.List;

public interface DashboardRepository {
    List<Student> getAllStudents();
    Student getMe();
    List<Task> getTasks();
    List<Request> getLeaves();
    List<Request> getCorrections();
    List<Request> getConcessions();
    List<Request> getMarks();
    List<Notice> getNotices();
    List<Request> getLowAttendance();
    boolean isResultPublished();
    List<String> getRoles();
}
