package com.eduerp.app.screens;

import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.eduerp.app.R;
import com.eduerp.app.data.*;
import com.eduerp.app.data.Models.*;
import com.eduerp.app.ui.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static com.eduerp.app.screens.Kit.*;
import static com.eduerp.app.screens.Registry.add;

/** Model 3 - Attendance. */
final class AttendanceScreens {
    private AttendanceScreens() {}

    private static class Marking {
        String key, group, date, subject, type;
        final Map<String, String> marks = new LinkedHashMap<>();
        int count(String v) { int n = 0; for (String m : marks.values()) if (m.equals(v)) n++; return n; }
    }
    private static Marking session;
    private static final Set<String> saved = new HashSet<>();

    static void register() {
        add(new Screen("mark", "attendance", "AT", "check", "Mark Attendance") {
            @Override public String title() { return word("Mark Attendance", "Lecture / Practical Attendance"); }
            @Override public void build(final Page p, String arg) {
                p.banner("Mark Attendance", word("Class → Division → Date", "Course → Subject → Session → Date"), "check", "green");
                Form f = new Form(p);
                groupFields(f, "", "");
                if (!school()) f.select("subject", "Subject", s("Data Structures", "DBMS", "Mathematics"), null)
                        .select("type", "Session type", s("Lecture", "Practical"), null).time("time", "Time", "09:00");
                f.date("date", "Date", true, Db.TODAY).submit("Load students →", new Form.Submit() {
                    @Override public void ok(Form f) {
                        if (f.get("date").compareTo(Db.TODAY) > 0) { f.error("date", "Future date is not allowed"); return; }
                        Marking m = new Marking();
                        m.group = group(f); m.date = f.get("date"); m.subject = f.get("subject"); m.type = f.get("type");
                        m.key = Session.inst + m.group + m.date + m.subject + m.type + f.get("time");
                        for (Student x : Session.roster()) if (x.group.equals(m.group)) m.marks.put(x.id, "P");
                        session = m;
                        p.act.go("roster", null);
                    }
                });
            }
        }.inMenu());

        add(new Screen("roster", "attendance", "AT", "clipboard", "Student Roster") {
            @Override public void build(final Page p, String arg) {
                if (session == null) { p.empty("Select a session first"); p.button("Select session", "mark"); return; }
                p.banner(session.group, date(session.date) + (session.subject.isEmpty() ? "" : " · " + session.subject + " · " + session.type), "clipboard", "green");
                if (session.marks.isEmpty()) {
                    p.empty("No assigned students in this group");
                    p.lightButton("Change selection", new Runnable() { @Override public void run() { p.act.back(); } });
                    return;
                }
                p.lightButton("✓ Mark all present", new Runnable() {
                    @Override public void run() { for (Map.Entry<String, String> e : session.marks.entrySet()) e.setValue("P"); p.act.refresh(); }
                });
                String[] options = school() ? new String[]{"P", "A", "L"} : new String[]{"P", "A"};
                for (final String id : session.marks.keySet()) {
                    Student st = Session.student(id);
                    View row = p.row(new Row(st.icon, st.name, "Roll " + st.roll).tone("green"));
                    LinearLayout extra = (LinearLayout) row.findViewById(R.id.extra);
                    final List<TextView> buttons = new ArrayList<>();
                    for (final String o : options) {
                        final TextView b = Ui.text(p.act, o, 12, Ui.MUTED, "extrabold");
                        b.setGravity(Gravity.CENTER);
                        b.setContentDescription(o.equals("P") ? "Present" : o.equals("A") ? "Absent" : "Late");
                        paint(p, b, o, o.equals(session.marks.get(id)));
                        b.setOnClickListener(new View.OnClickListener() {
                            @Override public void onClick(View v) {
                                session.marks.put(id, o);
                                for (TextView x : buttons) paint(p, x, x.getText().toString(), x == b);
                            }
                        });
                        buttons.add(b);
                        LinearLayout.LayoutParams lp = Ui.lp(p.dp(36), p.dp(36)); lp.leftMargin = p.dp(4);
                        extra.addView(b, lp);
                    }
                }
                p.hint(school() ? "P = Present · A = Absent · L = Late" : "P = Present · A = Absent");
                p.button("Save attendance", new Runnable() {
                    @Override public void run() {
                        if (saved.contains(session.key)) { p.act.toast("Duplicate: already saved. Use correction request."); return; }
                        p.act.confirm("Save attendance?", "Present " + session.count("P") + " · Absent " + session.count("A") + (school() ? " · Late " + session.count("L") : ""), "Save",
                                new Runnable() { @Override public void run() { saved.add(session.key); p.act.replace("att-summary", null); } });
                    }
                });
            }
            private void paint(Page p, TextView b, String value, boolean on) {
                int color = value.equals("P") ? Ui.OK : value.equals("A") ? Ui.DANGER : 0xFFD97706;
                b.setBackground(Ui.round(on ? color : 0xFFF0F1F9, p.dp(12)));
                b.setTextColor(on ? Color.WHITE : Ui.MUTED);
            }
        });
        add(new Screen("att-summary", "attendance", "AT", "check", "Attendance Saved") {
            @Override public void build(Page p, String arg) {
                if (session == null) { p.empty("Nothing saved yet"); return; }
                p.bigState("check", "Attendance saved", session.group + " · " + date(session.date));
                List<String[]> st = list(s("check", "" + session.count("P"), "Present", "green"), s("warning", "" + session.count("A"), "Absent", "red"));
                if (school()) st.add(s("clock", "" + session.count("L"), "Late", "orange"));
                p.stats(st);
                p.pair(p.buttonView("Request correction", "light", p.nav("corrections", null)), p.buttonView("Done", "", p.nav("dashboard", null)));
            }
        });

        add(new Screen("register", "attendance", "ATH", "clipboard", "Attendance Register") {
            @Override public void build(Page p, String arg) {
                p.note(word("Daily register · December 2026", "Subject session register · Data Structures"));
                String[] days = {"21", "22", "23", "24", "26"};
                String[][] cells = new String[Session.roster().size() + 1][days.length + 1];
                String[][] tones = new String[cells.length][days.length + 1];
                cells[0][0] = "Student";
                for (int j = 0; j < days.length; j++) cells[0][j + 1] = days[j] + " Dec";
                int i = 0;
                for (Student st : Session.roster()) {
                    cells[i + 1][0] = st.name.split(" ")[0];
                    for (int j = 0; j < days.length; j++) {
                        boolean absent = (i + j * 2) % 7 == 3 || (st.att < 75 && j % 2 == 1);
                        cells[i + 1][j + 1] = absent ? "A" : "P";
                        tones[i + 1][j + 1] = absent ? "red" : "green";
                    }
                    i++;
                }
                Grid.table(p, cells, tones, null, 56);
                for (Student st : Session.roster())
                    p.row(new Row(st.icon, st.name, "Open attendance detail").tag(st.att + "%", st.att < Session.threshold ? "red" : "green").go("att-detail", st.id));
                export(p);
            }
        }.inMenu());

        add(new Screen("att-detail", "attendance", "ATSPH", "calendar", "Student Attendance") {
            @Override public String title() { return is("S") ? "My Attendance" : is("P") ? "Child Attendance" : "Student Attendance"; }
            @Override public void build(Page p, String id) {
                if (is("P")) childPicker(p);
                Student found = Session.roster().get(0);
                for (Student x : Session.roster()) if (x.id.equals(id)) found = x;
                Student st = is("SP") ? Session.me() : found;
                p.banner(st.name, st.group + " · Overall " + st.att + "%", st.icon, st.att < Session.threshold ? "orange" : "green");
                if (st.att < Session.threshold) p.note("Low attendance alert: below the required " + Session.threshold + "%.", "red");
                p.section("December 2026");
                calendar(p, st);
                p.section(word("Subject view", "Subject attendance"));
                p.bars(new String[][]{{"Mathematics", "" + Math.max(st.att - 18, 0)}, {"English", "" + st.att}, {"Science", "" + Math.min(st.att + 3, 100)}, {"Computer", "" + Math.min(st.att + 1, 100)}});
                if (is("SP")) p.pair(p.buttonView("Request leave", "light", p.nav("leave-new", null)), p.buttonView("Report discrepancy", "", p.nav("correction-new", null)));
            }
        }.inMenu());

        add(new Screen("calendar-month", "attendance", "ATH", "date", "Daily / Monthly Calendar") {
            @Override public void build(Page p, String arg) {
                String who = p.tabs("who", names());
                calendar(p, byName(who));
            }
        }.inMenu());

        add(new Screen("attendance-reports", "attendance", "ATH", "chart", "Reports") {
            @Override public String title() { return word("Class / Monthly Reports", "Subject / Semester Reports"); }
            @Override public void build(Page p, String arg) {
                List<String> tabs = school() ? of("Daily", "Monthly", "Class-wise") : of("Subject", "Semester");
                if (!school() && is("AH")) tabs.add("Faculty completion");
                String r = p.tabs("rep", tabs);
                String[][] data;
                switch (r) {
                    case "Daily": data = new String[][]{{"Class 5-A", "96"}, {"Class 5-B", "92"}, {"Class 2-B", "89"}}; break;
                    case "Monthly": data = new String[][]{{"October", "94"}, {"November", "91"}, {"December", "93"}}; break;
                    case "Class-wise": data = new String[][]{{"Class 1", "97"}, {"Class 5", "94"}, {"Class 10", "88"}}; break;
                    case "Subject": data = new String[][]{{"Data Structures", "89"}, {"DBMS", "84"}, {"Mathematics", "72"}}; break;
                    case "Semester": data = new String[][]{{"Sem I", "91"}, {"Sem III", "87"}, {"Sem V", "83"}}; break;
                    default: data = new String[][]{{"Dr. Joshi", "100"}, {"Prof. Rao", "92"}, {"Ms. Khan", "78"}};
                }
                p.bars(data);
                export(p);
            }
        }.inMenu());

        add(new Screen("leaves", "attendance", "ATSPH", "door", "Leave Requests") {
            @Override public void build(Page p, String arg) {
                List<Row> rows = new ArrayList<>();
                for (Request l : Session.mine(Db.leaves)) rows.add(new Row("door", l.who, date(l.from) + " – " + date(l.to) + " · " + l.reason).tag(l.status).go("leave", l.id));
                p.list(rows, "Search leave", true, "No leave requests");
                if (is("SP")) p.button("＋ New leave request", "leave-new");
            }
        }.inMenu());
        add(new Screen("leave", "attendance", "ATSPH", "door", "Leave Detail") {
            @Override public void build(Page p, String id) {
                Request l = find(Session.mine(Db.leaves), id);
                if (l == null) { p.empty("Request not found"); return; }
                p.banner(l.who, "Leave request", "door", "green", l.status);
                p.kv("From", date(l.from), "To", date(l.to), "Reason", l.reason, "Status", l.status);
                if (is("ATH") && l.status.equals("Pending")) approve(p, l);
            }
        });
        add(new Screen("leave-new", "attendance", "SP", "door", "New Leave Request") {
            @Override public void build(final Page p, String arg) {
                p.banner("Leave request", Session.me().name, "door", "green");
                new Form(p).date("from", "From date", true, "").date("to", "To date", true, "").area("reason", "Reason", true, "")
                        .submit("Submit request", new Form.Submit() {
                    @Override public void ok(Form f) {
                        if (f.get("to").compareTo(f.get("from")) < 0) { f.error("to", "End date must be on or after start date"); return; }
                        Db.leaves.add(0, new Request(uid("l"), Session.me().name, "Leave", "", "Pending").range(f.get("from"), f.get("to")).reason(f.get("reason")));
                        p.act.back(); p.act.toast("Leave request submitted");
                    }
                });
            }
        });

        add(new Screen("corrections", "attendance", "ATSPH", "pencil", "Correction Requests") {
            @Override public String title() { return is("AH") ? "Correction Approvals" : "Correction Requests"; }
            @Override public void build(Page p, String arg) {
                List<Row> rows = new ArrayList<>();
                for (Request c : Session.mine(Db.corrections)) rows.add(new Row("pencil", c.who, date(c.date) + " · " + c.from + " → " + c.to).tag(c.status).go("correction", c.id));
                p.list(rows, "Search", true, "No correction requests");
                if (is("TSP")) p.button("＋ New correction request", "correction-new");
            }
        }.inMenu());
        add(new Screen("correction", "attendance", "ATSPH", "pencil", "Correction Detail") {
            @Override public void build(Page p, String id) {
                Request c = find(Session.mine(Db.corrections), id);
                if (c == null) { p.empty("Request not found"); return; }
                p.banner(c.who, "Attendance correction", "pencil", "green", c.status);
                p.kv("Date", date(c.date), "Recorded as", c.from, "Change to", c.to, "Reason", c.reason);
                if (is("AH") && c.status.equals("Pending")) approve(p, c);
            }
        });
        add(new Screen("correction-new", "attendance", "ATSP", "pencil", "Correction Request") {
            @Override public void build(final Page p, String arg) {
                p.banner("Correction request", "An approver will review it", "pencil", "green");
                new Form(p).select("who", "Student", array(names()), null).date("date", "Date", true, "")
                        .select("from", "Current status", s("Absent", "Present", "Late"), null).select("to", "Correct status", s("Present", "Absent", "Late"), null)
                        .area("reason", "Reason", true, "").submit("Submit correction", new Form.Submit() {
                    @Override public void ok(Form f) {
                        if (f.get("from").equals(f.get("to"))) { f.error("to", "Choose a different status"); return; }
                        if (f.get("date").compareTo(Db.TODAY) > 0) { f.error("date", "Future date is not allowed"); return; }
                        Db.corrections.add(0, new Request(uid("k"), f.get("who"), "Attendance", "", "Pending").range(f.get("from"), f.get("to")).on(f.get("date")).reason(f.get("reason")));
                        p.act.back(); p.act.toast("Correction submitted");
                    }
                });
            }
        });

        add(new Screen("low", "attendance", "ATH", "warning", "Low Attendance") {
            @Override public void build(Page p, String arg) {
                p.note("Students below " + Session.threshold + "% attendance.", "orange");
                List<Row> rows = new ArrayList<>();
                for (Student st : Kit.low()) rows.add(new Row(st.icon, st.name, st.group + " · Guardian: " + st.guardian).tag(st.att + "%", "red").tone("orange").go("att-detail", st.id));
                p.list(rows, "Search", false, "Everyone is above the threshold");
            }
        }.inMenu());
        add(new Screen("att-settings", "attendance", "A", "gear", "Attendance Settings") {
            @Override public void build(final Page p, String arg) {
                p.banner("Attendance rules", "Used for low attendance alerts", "gear", "green");
                new Form(p).number("th", "Minimum attendance %", true, "" + Session.threshold, 100).select("late", "Late counts as", s("Present", "Half day", "Absent"), null)
                        .submit("Save rules", new Form.Submit() {
                    @Override public void ok(Form f) { Session.threshold = f.num("th"); p.act.back(); p.act.toast("Threshold updated"); }
                });
            }
        }.inMenu());
    }

    /** December 2026 starts on a Tuesday. */
    private static void calendar(Page p, Student st) {
        List<Integer> absent = new ArrayList<>();
        for (int d : st.att < 75 ? new int[]{2, 3, 9, 15, 16, 22} : st.att < 95 ? new int[]{9, 22} : new int[]{22}) absent.add(d);
        String[][] cells = new String[6][7];
        String[][] tones = new String[6][7];
        cells[0] = new String[]{"M", "T", "W", "T", "F", "S", "S"};
        for (int d = 1; d <= 31; d++) {
            int r = 1 + d / 7, c = d % 7;
            String mark = "", tone = null;
            if (d == 25) { mark = "H"; tone = "orange"; }
            else if (c != 6 && d <= 26) { boolean a = absent.contains(d); mark = a ? "A" : "P"; tone = a ? "red" : "green"; }
            cells[r][c] = d + (mark.isEmpty() ? "" : "\n" + mark);
            tones[r][c] = tone;
        }
        Grid.table(p, cells, tones, null, 0);
        p.hint("P Present · A Absent · H Holiday");
    }
}
