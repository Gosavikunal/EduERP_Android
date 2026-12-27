package com.eduerp.app.data.repository;

import com.eduerp.app.data.Db;
import com.eduerp.app.data.Models.Notice;
import com.eduerp.app.data.Models.Payment;
import com.eduerp.app.data.Models.Request;
import com.eduerp.app.data.Models.Student;
import com.eduerp.app.data.Models.Task;
import com.eduerp.app.data.Session;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FakeDashboardRepository implements DashboardRepository {
    @Override
    public List<Student> getAllStudents() {
        return Session.allStudents();
    }

    @Override
    public Student getMe() {
        return Session.me();
    }

    @Override
    public List<Task> getTasks() {
        return Db.tasks;
    }

    @Override
    public List<Request> getLeaves() {
        return Db.leaves;
    }

    @Override
    public List<Request> getCorrections() {
        return Db.corrections;
    }

    @Override
    public List<Request> getConcessions() {
        return Db.concessions;
    }

    @Override
    public List<Request> getMarks() {
        return Db.marks;
    }

    @Override
    public List<Notice> getNotices() {
        return Session.notices();
    }

    @Override
    public List<Request> getLowAttendance() {
        // Return dummy low attendance list, keeping it simple as per AuthScreens
        List<Request> low = new ArrayList<>();
        low.add(new Request("1", "Riya Patil", "Attendance", "68%", "Pending"));
        return low;
    }

    @Override
    public boolean isResultPublished() {
        return Db.published;
    }

    @Override
    public List<String> getRoles() {
        return Arrays.asList(Session.roles());
    }
}
