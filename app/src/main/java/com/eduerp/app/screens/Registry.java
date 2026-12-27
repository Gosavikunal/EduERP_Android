package com.eduerp.app.screens;

import com.eduerp.app.data.Session;
import com.eduerp.app.ui.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** All screens, modules and the role-wise bottom navigation. */
public final class Registry {
    private Registry() {}
    private static final Map<String, Screen> screens = new LinkedHashMap<>();

    static void add(Screen s) { screens.put(s.id, s); }
    public static Screen get(String id) { return screens.get(id); }
    public static List<Screen> all() { return new ArrayList<>(screens.values()); }

    static {
        AuthScreens.register();
        StudentScreens.register();
        AttendanceScreens.register();
        FeeScreens.register();
        HomeworkScreens.register();
        ExamScreens.register();
        TimetableScreens.register();
        SharedScreens.register();
        Modules.register();
    }

    /** {label, icon, screen} - exactly as in the blueprint. */
    public static String[][] bottomTabs() {
        String[] home = {"Home", "home", "dashboard"}, att = {"Attendance", "calendar", "attendance"}, more = {"More", "puzzle", "more"},
                prof = {"Profile", Session.roleIcon(Session.role), "profile"};
        String[] students = {"Students", "student", "students"}, fees = {"Fees", "money", "fees"};
        switch (Session.inst + ":" + Session.role) {
            case "school:Admin": case "college:Admin": return new String[][]{home, students, att, fees, more};
            case "school:Teacher": return new String[][]{home, {"My Classes", "school", "my-classes"}, att, {"Homework", "books", "homework"}, more};
            case "school:Student": return new String[][]{home, {"Timetable", "clock", "tt-class"}, {"Homework", "books", "task-list"}, att, prof};
            case "school:Parent": return new String[][]{home, {"Child", "boy", "child"}, fees, {"Notices", "megaphone", "notices"}, prof};
            case "college:Faculty": return new String[][]{home, {"My Timetable", "clock", "tt-teacher"}, att, {"Assignments", "books", "homework"}, more};
            case "college:Student": return new String[][]{home, {"Timetable", "clock", "tt-class"}, att, {"Assignments", "books", "task-list"}, prof};
            default: return new String[][]{home, {"Department", "college", "department"}, att, {"Reports", "chart", "department-reports"}, more};
        }
    }
    /** {id, title, icon} */
    public static List<String[]> drawerItems() {
        List<String[]> out = new ArrayList<>();
        out.add(new String[]{"dashboard", "Dashboard", "home"});
        for (Screen m : Modules.mine()) out.add(new String[]{m.id, m.title(), m.icon});
        out.add(new String[]{"profile", "My Profile", Session.roleIcon(Session.role)});
        return out;
    }
}
