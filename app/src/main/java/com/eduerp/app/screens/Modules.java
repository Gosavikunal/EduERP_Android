package com.eduerp.app.screens;

import com.eduerp.app.data.*;
import com.eduerp.app.data.Models.*;
import com.eduerp.app.ui.*;
import java.util.ArrayList;
import java.util.List;
import static com.eduerp.app.screens.Kit.*;

/** The seven module dashboards plus "More" and "My Child". */
final class Modules {
    private Modules() {}
    private static final List<Screen> modules = new ArrayList<>();

    static List<Screen> mine() {
        List<Screen> o = new ArrayList<>();
        for (Screen m : modules) if (m.allowed()) o.add(m);
        return o;
    }

    private static void module(final String id, final String roles, final String icon, final String tone, final String desc, final String school, final String college) {
        Screen m = new Screen(id, "", roles, icon, school) {
            @Override public String title() { return word(school, college); }
            @Override public String roles() { return id.equals("fees") && Session.hodFees ? "ASPH" : roles; }
            @Override public void build(Page p, String arg) {
                p.banner(title(), Session.role + " · " + desc, icon, tone);
                p.stats(kpis(id));
                List<String[]> tiles = new ArrayList<>();
                for (Screen x : Registry.all()) {
                    if (!x.module.equals(id) || !x.menu || !x.allowed()) continue;
                    boolean own = x.id.equals("student-profile") || x.id.equals("edit-student");
                    tiles.add(s(x.icon, x.title(), tone, x.id, own ? Session.meId() : null));
                }
                if (id.equals("students") && is("SP")) tiles.add(0, s("idcard", is("P") ? "Child Profile" : "My Student Profile", tone, "student-profile", Session.meId()));
                if (id.equals("students") && is("SPT")) tiles.add(s("pencil", "Correction Request", tone, "edit-student", Session.meId()));
                if (id.equals("communication")) tiles.add(0, s("megaphone", "Announcements", tone, "notices", null));
                p.tiles(tiles);
            }
        };
        modules.add(m);
        Registry.add(m);
    }

    private static List<String[]> kpis(String id) {
        List<String[]> k = new ArrayList<>();
        int paid = 0, due = 0;
        for (Student x : Session.allStudents()) { paid += x.paid; due += x.due(); }
        boolean own = is("SP");
        Student me = Session.me();
        switch (id) {
            case "students":
                if (!own && !is("T")) {
                    int pending = 0;
                    for (Request d : Db.docs) if (d.status.equals("Pending")) pending++;
                    k.add(s("student", "" + Session.roster().size(), is("H") ? "Dept. roster" : "Students (demo)", "blue", "student-list"));
                    k.add(s("folder", "" + pending, "Docs pending", "orange", is("A") ? "documents" : null));
                }
                break;
            case "attendance":
                if (own) {
                    k.add(s("trend", me.att + "%", "Attendance", "green", null));
                    k.add(s("door", "" + Session.mine(Db.leaves).size(), "Leave requests", "orange", "leaves"));
                } else {
                    k.add(s("trend", average() + "%", "Average", "green", null));
                    k.add(s("warning", "" + low().size(), "Low attendance", "red", "low"));
                }
                break;
            case "fees":
                if (is("A")) {
                    k.add(s("money", inr(paid), "Collected", "green", "pay-history"));
                    k.add(s("hourglass", inr(due), "Pending", "orange", "pending-fees"));
                } else if (own) {
                    k.add(s("check", inr(me.paid), "Paid", "green", null));
                    k.add(s("hourglass", inr(me.due()), "Balance", "orange", "fee-detail"));
                }
                break;
            case "homework":
                int open = 0, unread = 0;
                for (Task t : Db.tasks) if (t.state.equals("Published")) open++;
                for (Notice n : Session.notices()) if (!n.read) unread++;
                k.add(s("books", "" + open, "Open tasks", "pink", "task-list"));
                k.add(s("bell", "" + unread, "New notices", "purple", "notices"));
                break;
            case "exams":
                k.add(s("date", "04 Jan", "Next exam", "orange", "exam-schedule"));
                k.add(s("trophy", Db.published ? "Published" : "Draft", "Term result", "green", null));
                break;
            case "timetable":
                k.add(s("clock", "4", "Periods Monday", "blue", null));
                k.add(s("repeat", "" + Db.subs.size(), "Substitutions", "orange", is("ATH") ? "substitution" : null));
                break;
            default:
        }
        return k;
    }

    static void register() {
        module("students", "ATSPH", "student", "blue", "Profiles, admission, documents", "Student Management", "Student Management");
        module("attendance", "ATSPH", "calendar", "green", "Mark, view, leave, reports", "Attendance", "Attendance");
        module("fees", "ASP", "money", "purple", "Dues, payments, receipts", "Fees Management", "Fees Management");
        module("homework", "ATSPH", "books", "pink", "Tasks, notices, material", "Homework & Notices", "Assignments & Circulars");
        module("exams", "ATSPH", "memo", "orange", "Schedule, marks, results", "Exams & Results", "Exams & Results");
        module("timetable", "ATSPH", "clock", "blue", "Weekly schedule, rooms", "Timetable", "Timetable");
        module("communication", "ATSPH", "megaphone", "purple", "Messages, calendar, utilities", "Communication & Admin", "Communication & Admin");

        Registry.add(new Screen("more", "", "ATH", "puzzle", "More") {
            @Override public void build(Page p, String arg) {
                p.banner("More", "All modules for your role", "puzzle", "purple");
                List<String[]> t = new ArrayList<>();
                for (Screen m : mine()) t.add(s(m.icon, m.title(), "purple", m.id));
                t.add(s(Session.roleIcon(Session.role), "My Profile", "blue", "profile"));
                p.tiles(t);
            }
        });
        Registry.add(new Screen("child", "", "P", "boy", "My Child") {
            @Override public void build(Page p, String arg) {
                childPicker(p);
                Student me = Session.me();
                p.banner(me.name, me.group, me.icon, "blue");
                p.tiles(list(s("idcard", "Profile", "blue", "student-profile", me.id), s("calendar", "Attendance", "blue", "att-detail"),
                        s("books", "Homework", "blue", "task-list"), s("clock", "Timetable", "blue", "tt-class"),
                        s("date", "Exam Schedule", "blue", "exam-schedule"), s("trophy", "Results", "blue", "report-card"),
                        s("door", "Leave", "blue", "leaves"), s("envelope", "Contact School", "blue", "messages")));
            }
        });
    }
}
