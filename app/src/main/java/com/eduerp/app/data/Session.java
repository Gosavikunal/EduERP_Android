package com.eduerp.app.data;

import com.eduerp.app.data.Models.Student;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Logged-in user, selected institution and role scope. The server must enforce the same scope. */
public final class Session {
    private Session() {}
    public static String inst = "school", role = "Admin", year = "2026-2027", child = "s1";
    public static String schoolName = "Sunrise Public School", collegeName = "ABC Arts & Science College";
    public static int threshold = 75;
    public static boolean hodFees, loggedIn, conflictResolved;
    public static final Map<String, String> ui = new HashMap<>();   // tab selections on the current screen

    public static boolean isSchool() { return inst.equals("school"); }
    public static String word(String school, String college) { return isSchool() ? school : college; }
    public static String instName() { return isSchool() ? schoolName : collegeName; }
    public static String instCode() { return word("SPS001", "ABC002"); }
    public static String instIcon() { return word("school", "college"); }
    public static String[] roles() { return isSchool() ? new String[]{"Admin","Teacher","Student","Parent"} : new String[]{"Admin","Faculty","Student","HOD"}; }

    /** A=Admin, T=Teacher/Faculty, S=Student, P=Parent, H=HOD */
    public static String code() { return role.equals("Faculty") ? "T" : role.substring(0, 1); }
    public static boolean is(String letters) { return letters.contains(code()); }

    public static String roleIcon(String r) {
        switch (r) {
            case "Admin": return "admin";
            case "Teacher": case "HOD": return "woman-teacher";
            case "Faculty": return "man-teacher";
            case "Parent": return "family";
            default: return "boy";
        }
    }
    public static String personName() {
        switch (role) {
            case "Admin": return "Priya Deshpande";
            case "Teacher": return "Amit Deshmukh";
            case "Faculty": return "Dr. Neha Joshi";
            case "Parent": return "Sunita Sharma";
            case "HOD": return "Prof. R. Kulkarni";
            default: return "Aarav Sharma";
        }
    }

    public static List<Student> allStudents() { return isSchool() ? Db.school : Db.college; }
    public static Student student(String id) {
        for (Student s : allStudents()) if (s.id.equals(id)) return s;
        return allStudents().get(0);
    }
    public static String meId() { return isSchool() ? (role.equals("Parent") ? child : "s1") : "c1"; }
    public static Student me() { return student(meId()); }

    /** Students this role is allowed to see. */
    public static List<Student> roster() {
        List<Student> out = new ArrayList<>();
        if (is("A")) out.addAll(allStudents());
        else if (is("SP")) out.add(me());
        else for (Student s : allStudents()) if (isSchool() ? s.group.equals("5-A") : s.group.startsWith("B.Sc")) out.add(s);
        return out;
    }
    public static List<Models.Request> mine(List<Models.Request> in) {
        List<Models.Request> out = new ArrayList<>();
        for (Models.Request r : in) {
            if (is("SP")) { if (r.who.equals(me().name)) out.add(r); }
            else if (is("TH")) { for (Student s : roster()) if (s.name.equals(r.who)) { out.add(r); break; } }
            else out.add(r);
        }
        return out;
    }
    public static List<Models.Notice> notices() {
        List<Models.Notice> out = new ArrayList<>();
        for (Models.Notice n : Db.notices) if (!n.audience.equals("Staff") || is("ATH")) out.add(n);
        return out;
    }
}
