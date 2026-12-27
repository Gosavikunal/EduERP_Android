package com.eduerp.app.screens;

import com.eduerp.app.data.*;
import com.eduerp.app.data.Models.*;
import com.eduerp.app.ui.*;
import java.util.HashMap;
import java.util.Map;
import static com.eduerp.app.screens.Kit.*;
import static com.eduerp.app.screens.Registry.add;

/** Model 7 - Timetable. A cell is {subject, teacher, room, tone}. */
final class TimetableScreens {
    private TimetableScreens() {}
    private static final Map<String, String[][][]> grids = new HashMap<>();

    private static String[][][] grid() {
        String[][][] g = grids.get(Session.inst);
        if (g != null) return g;
        String[][] subs = school()
                ? new String[][]{{"Maths", "A. Deshmukh", "A-101", "blue"}, {"English", "R. Patil", "A-102", "pink"}, {"Science", "R. More", "Lab 1", "green"}, {"History", "S. Khan", "A-101", "orange"}, {"Computer", "P. Rao", "Lab 2", "purple"}}
                : new String[][]{{"DS", "Dr. Joshi", "A-101", "blue"}, {"DBMS", "Prof. Rao", "A-102", "pink"}, {"DS Lab", "Dr. Joshi", "Lab 1", "green"}, {"Maths", "Ms. Khan", "A-101", "orange"}, {"OS", "Mr. More", "A-103", "purple"}};
        g = new String[Db.DAYS.length][Db.PERIODS.length][];
        for (int i = 0; i < Db.DAYS.length; i++)
            for (int j = 0; j < Db.PERIODS.length; j++)
                g[i][j] = Db.DAYS[i].equals("Sat") && j > 1 ? null : subs[(i + j) % subs.length];
        grids.put(Session.inst, g);
        return g;
    }
    private static String myTeacher() { return word("A. Deshmukh", "Dr. Joshi"); }
    private static int dayIndex(String d) { for (int i = 0; i < Db.DAYS.length; i++) if (Db.DAYS[i].equals(d)) return i; return 0; }

    private static void week(final Page p, final String teacher, final boolean editable) {
        String[][] cells = new String[Db.DAYS.length + 1][Db.PERIODS.length + 1];
        String[][] tones = new String[cells.length][Db.PERIODS.length + 1];
        cells[0][0] = "";
        System.arraycopy(Db.PERIODS, 0, cells[0], 1, Db.PERIODS.length);
        for (int i = 0; i < Db.DAYS.length; i++) {
            cells[i + 1][0] = Db.DAYS[i];
            for (int j = 0; j < Db.PERIODS.length; j++) {
                String[] c = grid()[i][j];
                boolean show = c != null && (teacher == null || c[1].equals(teacher));
                cells[i + 1][j + 1] = show ? c[0] + "\n" + c[2] : editable ? "＋" : "—";
                tones[i + 1][j + 1] = show ? c[3] : null;
            }
        }
        Grid.table(p, cells, tones, editable ? new Grid.CellClick() {
            @Override public void on(int row, int column) { p.act.go("slot", Db.DAYS[row - 1] + "," + (column - 1)); }
        } : null, 70);
    }
    private static void dayList(Page p, String teacher) {
        String d = p.tabs("day", of(Db.DAYS));
        int before = p.root.getChildCount();
        String[][] day = grid()[dayIndex(d)];
        for (int j = 0; j < day.length; j++) {
            String[] c = day[j];
            if (c == null || (teacher != null && !c[1].equals(teacher))) continue;
            p.row(new Row(c[0].contains("Lab") ? "flask" : "books", Db.PERIODS[j] + " · " + c[0], c[1] + " · Room " + c[2]).tag("Scheduled"));
        }
        if (p.root.getChildCount() == before) p.empty("No classes", "sparkles");
    }

    static void register() {
        add(new Screen("tt-create", "timetable", "A", "plus", "Create Timetable") {
            @Override public void build(final Page p, String arg) {
                p.banner("Create timetable", "Step 1: group · Step 2: fill weekly grid", "calendar", "blue");
                p.note("Step 1 of 3 · Select group");
                Form f = new Form(p);
                f.select("year", "Academic year", s("2026-2027", "2027-2028"), null);
                groupFields(f, "", "");
                f.date("from", "Effective from", true, "").submit("Next: weekly grid →", new Form.Submit() {
                    @Override public void ok(Form f) { p.act.go("tt-grid", null); }
                });
            }
        }.inMenu());
        add(new Screen("tt-grid", "timetable", "A", "calendar", "Weekly Grid Editor") {
            @Override public void build(final Page p, String arg) {
                p.note("Tap any cell to set subject, teacher and room. Swipe sideways to see all periods.", "blue");
                week(p, null, true);
                p.pair(p.buttonView("Check conflicts", "light", p.nav("conflicts", null)), p.buttonView("Publish", "", new Runnable() {
                    @Override public void run() {
                        p.act.confirm("Publish timetable?", "Teachers, students and parents will get a change alert.", "Publish",
                                new Runnable() { @Override public void run() { p.act.replace("published-tt", null); p.act.toast("Timetable published"); } });
                    }
                }));
            }
        }.inMenu());
        add(new Screen("slot", "timetable", "A", "clock", "Edit Period") {
            @Override public void build(final Page p, String key) {
                String[] k = (key == null ? "Mon,0" : key).split(",");
                final int d = dayIndex(k[0]), j = Integer.parseInt(k[1]);
                final String[] c = grid()[d][j];
                p.banner(k[0] + " · " + Db.PERIODS[j], "Subject + teacher + room", "clock", "blue");
                new Form(p).text("s", word("Subject", "Subject / Practical"), true, c == null ? "" : c[0]).text("t", word("Teacher", "Faculty"), true, c == null ? "" : c[1])
                        .plain("room", "Room / Lab", true, c == null ? "" : c[2]).submit("Save period", new Form.Submit() {
                    @Override public void ok(Form f) {
                        grid()[d][j] = new String[]{f.get("s"), f.get("t"), f.get("room"), c == null ? "purple" : c[3]};
                        p.act.back(); p.act.toast("Period saved as draft");
                    }
                });
            }
        });

        add(new Screen("tt-class", "timetable", "ASPH", "calendar", "Class Timetable") {
            @Override public String title() { return is("S") ? "My Timetable" : is("P") ? "Child Timetable" : word("Class Timetable", "Course / Semester Timetable"); }
            @Override public void build(Page p, String arg) {
                if (is("P")) childPicker(p);
                p.banner(is("SP") ? Session.me().group : word("Class 5-A", "B.Sc. CS · Sem III"), "With room details", "calendar", "blue");
                dayList(p, null);
                p.section("Week view");
                week(p, null, false);
                if (is("P")) { p.section("Substitutions"); p.row(new Row("repeat", "Mon · Period 2", "Ms. Patil will take the class").tag("Scheduled")); }
            }
        }.inMenu());
        add(new Screen("tt-teacher", "timetable", "ATH", "woman-teacher", "Teacher Timetable") {
            @Override public String title() { return word("Teacher Timetable", "Faculty Timetable"); }
            @Override public void build(Page p, String arg) {
                p.banner(is("T") ? Session.personName() : myTeacher(), word("Teacher-wise schedule", "Faculty-wise schedule"), word("woman-teacher", "man-teacher"), "blue");
                dayList(p, myTeacher());
                if (is("T")) p.button("Take attendance", "mark");
                p.section("Week view");
                week(p, myTeacher(), false);
                if (is("T")) p.lightButton("Report / request substitution", "substitution");
            }
        }.inMenu());
        add(new Screen("published-tt", "timetable", "ATSPH", "date", "Published Timetable") {
            @Override public void build(Page p, String arg) {
                p.note("Version 3 · Published 24 Dec 2026", "green");
                p.row(new Row("bell", "Change alert", "Monday period 2 has a substitute").tag("New"));
                week(p, is("T") ? myTeacher() : null, false);
                p.lightButton("Download / Print", say(p, "Demo: timetable download requested"));
            }
        }.inMenu());
        add(new Screen("subject-allocation", "timetable", "AH", "books", "Subject Allocation") {
            @Override public void build(final Page p, String arg) {
                for (String[] c : grid()[0]) if (c != null) p.row(new Row("books", c[0], c[1]).tag("Active"));
                p.section("Allocate");
                Form f = new Form(p);
                groupFields(f, "", "");
                f.text("s", "Subject", true, "").text("t", word("Teacher", "Faculty"), true, "").submit("Allocate", new Form.Submit() {
                    @Override public void ok(Form f) { p.act.back(); p.act.toast("Subject allocated"); }
                });
            }
        }.inMenu());
        add(new Screen("room-allocation", "timetable", "AH", "seat", "Room / Lab Allocation") {
            @Override public void build(final Page p, String arg) {
                p.row(new Row("seat", "A-101", "Classroom · 40").tag("Active"));
                p.row(new Row("seat", "A-102", "Classroom · 40").tag("Active"));
                p.row(new Row("flask", "Lab 1", "Laboratory · 30").tag("Active"));
                p.section("Add room");
                new Form(p).plain("name", "Room / Lab name", true, "").select("type", "Type", s("Classroom", "Laboratory", "Seminar Hall"), null)
                        .number("cap", "Capacity", true, "").submit("Save", new Form.Submit() {
                    @Override public void ok(Form f) { p.act.back(); p.act.toast("Room saved"); }
                });
            }
        }.inMenu());
        add(new Screen("conflicts", "timetable", "AH", "warning", "Conflict Detection") {
            @Override public void build(final Page p, String arg) {
                if (Session.conflictResolved) { p.empty("No conflicts found", "check"); return; }
                p.row(new Row("warning", "Mon 09:00 · Lab 1 double booked", word("Class 5-A and Class 6-A", "B.Sc. CS Sem III and Sem V")).tag("Conflict").tone("red"));
                p.section("Resolve");
                new Form(p).select("room", "Move second group to", s("Lab 2", "Seminar Hall", "A-103"), null).text("note", "Note", false, "").submit("Resolve conflict", new Form.Submit() {
                    @Override public void ok(Form f) { Session.conflictResolved = true; p.act.refresh(); p.act.toast("Conflict resolved"); }
                });
            }
        }.inMenu());
        add(new Screen("substitution", "timetable", "ATH", "repeat", "Substitution / Reschedule") {
            @Override public void build(final Page p, String arg) {
                for (Request x : Db.subs) {
                    p.row(new Row("repeat", x.type, x.detail).tag(x.status));
                    if (is("AH") && x.status.equals("Pending")) approve(p, x);
                }
                p.section("New request");
                new Form(p).date("date", "Date", true, "").select("period", "Period", Db.PERIODS, null).select("to", "Substitute", s("Ms. Patil", "Mr. More", "Prof. Rao"), null)
                        .area("reason", "Reason", true, "").submit("Submit", new Form.Submit() {
                    @Override public void ok(Form f) {
                        Db.subs.add(0, new Request(uid("u"), "", "Period " + f.get("period"), f.get("to") + " · " + date(f.get("date")), "Pending"));
                        p.act.refresh(); p.act.toast("Substitution requested");
                    }
                });
            }
        }.inMenu());
        add(new Screen("workload", "timetable", "AH", "chart", "Workload Reports") {
            @Override public void build(Page p, String arg) {
                p.bars(school() ? new String[][]{{"A. Deshmukh", "90", "27 periods"}, {"R. Patil", "73", "22 periods"}, {"R. More", "60", "18 periods"}}
                        : new String[][]{{"Dr. Joshi", "90", "18 hrs"}, {"Prof. Rao", "80", "16 hrs"}, {"Ms. Khan", "65", "13 hrs"}});
                export(p);
            }
        }.inMenu());
    }
}
