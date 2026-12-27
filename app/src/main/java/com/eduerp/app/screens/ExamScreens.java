package com.eduerp.app.screens;

import com.eduerp.app.data.*;
import com.eduerp.app.data.Models.*;
import com.eduerp.app.ui.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static com.eduerp.app.screens.Kit.*;
import static com.eduerp.app.screens.Registry.add;

/** Model 6 - Examination and Results. */
final class ExamScreens {
    private ExamScreens() {}
    private static final Map<String, String> entered = new HashMap<>();   // subject:studentId -> marks
    private static String lastSubject;
    private static final List<Integer> lastMarks = new ArrayList<>();

    private static String[] types() { return school() ? s("Unit Test", "Term Exam") : s("Internal Exam", "Semester Exam"); }
    private static String grade(int pct) {
        for (int i = 0; i < Db.gradeBands.size(); i++) if (pct >= Db.gradeBands.get(i)[0]) return Db.gradeNames.get(i);
        return "F";
    }

    private static void result(final Page p, boolean college) {
        if (!Db.published && is("SP")) { p.empty("Result is not published yet", "hourglass"); return; }
        if (is("P")) childPicker(p);
        Student st = is("SP") ? Session.me() : Session.roster().get(0);
        int total = 0;
        for (String[] r : Db.RESULTS) total += Integer.parseInt(r[1]);
        int pct = Math.round(total / (float) Db.RESULTS.length);
        p.banner(st.name, st.group + " · " + (college ? "Semester result" : "Term 1 report card"), "trophy", "orange");
        p.stats(college ? list(s("trophy", "8.7", "SGPA", "orange"), s("medal", "8.6", "CGPA", "purple"))
                : list(s("chart", pct + "%", "Percentage", "green"), s("medal", grade(pct), "Grade", "purple")));
        for (String[] r : Db.RESULTS) p.row(new Row("books", r[0], r[1] + " / 100" + (college ? " · " + r[2] + " credits" : "")).tag(grade(Integer.parseInt(r[1])), "green").tone("orange"));
        p.button("Download / Print", say(p, "Demo: result download requested"));
        if (is("S")) p.lightButton("Request revaluation", p.nav("reval-new", null));
    }

    static void register() {
        add(new Screen("exam-setup", "exams", "A", "gear", "Exam Types & Setup") {
            @Override public void build(final Page p, String arg) {
                for (String t : types()) p.row(new Row("memo", t, word("Written", "Theory + Practical")).tag("Active").tone("orange"));
                p.section("Add exam type");
                new Form(p).text("name", "Type name", true, "").select("parts", "Components", s("Theory", "Theory + Practical", "Practical"), null)
                        .number("weight", "Weightage %", true, "", 100).submit("Save type", new Form.Submit() {
                    @Override public void ok(Form f) { p.act.refresh(); p.act.toast("Exam type saved"); }
                });
            }
        }.inMenu());
        add(new Screen("exam-create", "exams", "A", "plus", "Create Exam") {
            @Override public void build(final Page p, String arg) {
                p.banner("Create exam", types()[0] + " / " + types()[1], "memo", "orange");
                Form f = new Form(p);
                f.select("type", "Exam type", types(), null).text("name", "Exam name", true, "");
                groupFields(f, "", "");
                f.date("start", "Start date", true, "").date("end", "End date", true, "").number("max", "Maximum marks", true, "100").submit("Create exam", new Form.Submit() {
                    @Override public void ok(Form f) {
                        if (f.get("end").compareTo(f.get("start")) < 0) { f.error("end", "End date must be after start date"); return; }
                        if (f.num("max") <= 0) { f.error("max", "Maximum marks must be greater than 0"); return; }
                        p.act.replace("subject-map", null); p.act.toast("Exam created. Now map subjects.");
                    }
                });
            }
        }.inMenu());
        add(new Screen("subject-map", "exams", "A", "books", "Subject Mapping") {
            @Override public void build(final Page p, String arg) {
                p.note("Select the subjects that are part of this exam.", "orange");
                Form f = new Form(p);
                for (String x : school() ? s("Mathematics", "English", "Science", "History", "Computer") : s("Data Structures", "DBMS", "Mathematics", "DS Lab (Practical)")) f.check(x, x, true);
                f.submit("Save mapping", new Form.Submit() {
                    @Override public void ok(Form f) {
                        if (f.checked().isEmpty()) p.act.toast("Select at least one subject");
                        else { p.act.back(); p.act.toast("Subjects mapped"); }
                    }
                });
            }
        }.inMenu());
        add(new Screen("exam-schedule", "exams", "ATSPH", "date", "Exam Schedule") {
            @Override public void build(Page p, String arg) {
                if (is("P")) childPicker(p);
                for (String[] e : Db.EXAMS) p.row(new Row("date", e[1], e[0] + " · " + e[2] + " · " + e[3] + " marks").tag("Scheduled").tone("orange"));
                p.lightButton("Download schedule", say(p, "Demo: schedule download requested"));
            }
        }.inMenu());

        add(new Screen("marks", "exams", "AT", "pencil", "Mark Entry") {
            @Override public void build(final Page p, String arg) {
                final String subject = p.tabs("msub", of("Mathematics", "Science", "English"));
                p.note(subject + " · Maximum 100. Marks are validated before submission.", "orange");
                final List<Student> students = Session.roster();
                Form f = new Form(p);
                for (Student x : students) {
                    String v = entered.get(subject + ":" + x.id);
                    f.number(x.id, x.name + " · Roll " + x.roll, true, v == null ? "" : v, 100);
                }
                f.submit("Validate marks", new Form.Submit() {
                    @Override public void ok(Form f) {
                        lastSubject = subject; lastMarks.clear();
                        for (Student x : students) { entered.put(subject + ":" + x.id, f.get(x.id)); lastMarks.add(f.num(x.id)); }
                        p.act.go("validate", null);
                    }
                });
            }
        }.inMenu());
        add(new Screen("validate", "exams", "AT", "check", "Marks Validation") {
            @Override public void build(final Page p, String arg) {
                if (lastSubject == null || lastMarks.isEmpty()) { p.empty("Enter marks first"); p.button("Mark entry", "marks"); return; }
                int high = 0, sum = 0, below = 0;
                for (int m : lastMarks) { high = Math.max(high, m); sum += m; if (m < 40) below++; }
                p.banner(lastSubject, "Check before submitting for approval", "check", "orange");
                p.stats(list(s("student", "" + lastMarks.size(), "Students", "blue"), s("trophy", "" + high, "Highest", "green"),
                        s("chart", "" + Math.round(sum / (float) lastMarks.size()), "Average", "purple"), s("warning", "" + below, "Below pass", "red")));
                p.pair(p.buttonView("Edit", "light", new Runnable() { @Override public void run() { p.act.back(); } }),
                        p.buttonView("Submit for approval", "", new Runnable() {
                    @Override public void run() {
                        p.act.confirm("Submit marks?", "After submission you cannot edit without approval.", "Submit", new Runnable() {
                            @Override public void run() {
                                for (Request r : Db.marks) if (r.type.equals(lastSubject)) r.status = "Pending approval";
                                p.act.replace("exams", null); p.act.toast("Sent for approval");
                            }
                        });
                    }
                }));
            }
        });
        add(new Screen("grade-setup", "exams", "A", "ruler", "Grade Setup") {
            @Override public void build(final Page p, String arg) {
                for (int i = 0; i < Db.gradeNames.size(); i++) {
                    int[] b = Db.gradeBands.get(i);
                    p.row(new Row("medal", "Grade " + Db.gradeNames.get(i), b[0] + "–" + b[1] + "% · Grade point " + b[2]).tone("orange"));
                }
                p.section("Add / update grade");
                new Form(p).plain("g", "Grade name", true, "").number("min", "Minimum %", true, "", 100).number("max", "Maximum %", true, "", 100)
                        .number("p", "Grade point", true, "", 10).submit("Save grade", new Form.Submit() {
                    @Override public void ok(Form f) {
                        if (f.num("max") < f.num("min")) { f.error("max", "Maximum must be above minimum"); return; }
                        String name = f.get("g").toUpperCase();
                        int old = Db.gradeNames.indexOf(name);
                        if (old >= 0) { Db.gradeNames.remove(old); Db.gradeBands.remove(old); }
                        int at = 0;
                        while (at < Db.gradeBands.size() && Db.gradeBands.get(at)[0] > f.num("min")) at++;
                        Db.gradeNames.add(at, name); Db.gradeBands.add(at, new int[]{f.num("min"), f.num("max"), f.num("p")});
                        p.act.refresh(); p.act.toast("Grade saved");
                    }
                });
            }
        }.inMenu());
        add(new Screen("calc", "exams", "A", "chart", "Result Calculation") {
            @Override public void build(Page p, String arg) {
                p.note(word("Percentage and grade are calculated from the grade rules.", "SGPA / CGPA use configured grade points and credits."), "orange");
                int[] demo = {82, 91, 54, 88, 73, 79, 66};
                int i = 0;
                for (Student x : Session.roster()) {
                    int v = demo[i++ % demo.length];
                    String sub = school() ? v + "% · Grade " + grade(v) : String.format("SGPA %.2f · CGPA %.2f", v / 10f + 0.4f, v / 10f + 0.2f);
                    p.row(new Row(x.icon, x.name, sub).tag(v < 40 ? "Low" : "Good").tone("orange"));
                }
                p.button("Send to approval", "approvals");
            }
        }.inMenu());

        add(new Screen("approvals", "exams", "AH", "check", "Approval Queue") {
            private void item(Page p, Request r, String icon, String title, String sub) {
                p.row(new Row(icon, title, sub).tag("Pending"));
                approve(p, r);
            }
            @Override public void build(Page p, String arg) {
                int before = p.root.getChildCount();
                for (Request r : Db.marks) if (r.status.equals("Pending approval")) item(p, r, "memo", r.type + " marks", r.detail);
                for (Request r : Db.corrections) if (r.status.equals("Pending")) item(p, r, "pencil", "Attendance: " + r.who, r.from + " → " + r.to);
                for (Request r : Db.revals) if (r.status.equals("Pending")) item(p, r, "repeat", "Revaluation: " + r.who, r.type);
                if (is("A")) for (Request r : Db.certs) if (r.status.equals("Pending")) item(p, r, "scroll", r.type, r.who);
                if (p.root.getChildCount() == before) p.empty("No pending approvals", "check");
            }
        }.inMenu());
        add(new Screen("publish-result", "exams", "A", "rocket", "Publish Result") {
            @Override public void build(final Page p, String arg) {
                int waiting = 0;
                for (Request r : Db.marks) { p.row(new Row("memo", r.type, r.detail).tag(r.status).tone("orange")); if (!r.status.equals("Approved")) waiting++; }
                p.note(Db.published ? "Term 1 result is published." : waiting > 0 ? waiting + " subject(s) are not approved yet." : "All subjects approved. Ready to publish.",
                        !Db.published && waiting > 0 ? "red" : "green");
                final int left = waiting;
                if (Db.published) p.lightButton("Unpublish", new Runnable() {
                    @Override public void run() {
                        p.act.confirm("Unpublish result?", "It will be hidden from students and parents.", "Unpublish",
                                new Runnable() { @Override public void run() { Db.published = false; p.act.refresh(); } });
                    }
                });
                else p.button("Publish result", new Runnable() {
                    @Override public void run() {
                        if (left > 0) { p.act.toast("Publish only after all subjects are approved"); return; }
                        p.act.confirm("Publish result?", "Students and parents will see it.", "Publish",
                                new Runnable() { @Override public void run() { Db.published = true; p.act.refresh(); p.act.toast("Result published"); } });
                    }
                });
            }
        }.inMenu());

        add(new Screen("report-card", "exams", "ATSPH", "scroll", "Report Card") {
            @Override public void build(Page p, String arg) { result(p, false); }
        }.only("school").inMenu());
        add(new Screen("sgpa", "exams", "ATSH", "trophy", "Result · SGPA / CGPA") {
            @Override public void build(Page p, String arg) { result(p, true); }
        }.only("college").inMenu());

        add(new Screen("revals", "exams", "ASH", "repeat", "Revaluation Requests") {
            @Override public void build(Page p, String arg) {
                List<Row> rows = new ArrayList<>();
                for (Request c : Session.mine(Db.revals)) rows.add(new Row("repeat", c.who + " · " + c.type, c.reason).tag(c.status).tone("orange").go("reval", c.id));
                p.list(rows, "Search", true, "No requests");
                if (is("S")) p.button("＋ New request", "reval-new");
            }
        }.inMenu());
        add(new Screen("reval", "exams", "ASH", "repeat", "Revaluation Detail") {
            @Override public void build(Page p, String id) {
                Request c = find(Session.mine(Db.revals), id);
                if (c == null) { p.empty("Request not found"); return; }
                p.banner(c.who, c.type, "repeat", "orange", c.status);
                p.kv("Reason", c.reason, "Status", c.status);
                if (is("AH") && c.status.equals("Pending")) approve(p, c);
            }
        });
        add(new Screen("reval-new", "exams", "S", "repeat", "Revaluation Request") {
            @Override public void build(final Page p, String arg) {
                p.banner("Revaluation", "Or report a discrepancy", "repeat", "orange");
                List<String> subjects = new ArrayList<>();
                for (String[] r : Db.RESULTS) subjects.add(r[0]);
                new Form(p).select("subject", "Subject", array(subjects), null).area("reason", "Reason", true, "").submit("Submit", new Form.Submit() {
                    @Override public void ok(Form f) {
                        for (Request r : Db.revals)
                            if (r.who.equals(Session.me().name) && r.type.equals(f.get("subject")) && r.status.equals("Pending")) { f.error("subject", "A request for this subject is already pending"); return; }
                        Db.revals.add(0, new Request(uid("v"), Session.me().name, f.get("subject"), "", "Pending").reason(f.get("reason")));
                        p.act.replace("revals", null); p.act.toast("Request submitted");
                    }
                });
            }
        });
        add(new Screen("exam-reports", "exams", "ATH", "chart", "Performance Reports") {
            @Override public void build(Page p, String arg) {
                p.stats(list(s("check", "92%", "Pass rate", "green"), s("chart", "76%", "Average", "purple")));
                p.section("Subject pass %");
                String[][] data = new String[Db.RESULTS.length][];
                for (int i = 0; i < data.length; i++) data[i] = s(Db.RESULTS[i][0], "" + Math.min(Integer.parseInt(Db.RESULTS[i][1]) + 8, 100));
                p.bars(data);
                export(p);
            }
        }.inMenu());
    }
}
