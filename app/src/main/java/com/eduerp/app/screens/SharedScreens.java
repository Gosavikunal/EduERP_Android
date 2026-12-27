package com.eduerp.app.screens;

import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.eduerp.app.data.*;
import com.eduerp.app.data.Models.*;
import com.eduerp.app.ui.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import static com.eduerp.app.screens.Kit.*;
import static com.eduerp.app.screens.Registry.add;

/** Communication and administration. */
final class SharedScreens {
    private SharedScreens() {}

    private static Chat chat(String id) { for (Chat c : Db.chats) if (c.id.equals(id) && c.roles.contains(Session.code())) return c; return null; }
    private static User user(String id) { for (User u : Db.users) if (u.id.equals(id)) return u; return null; }
    private static long time(String d) {
        try { return new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).parse(d).getTime(); } catch (ParseException e) { return 0; }
    }

    private static void service(String id, final String title, final String icon, String onlyInst, final String[][] rows) {
        Screen s = new Screen(id, "communication", "ASPH", icon, title) {
            @Override public void build(Page p, String arg) {
                for (String[] r : rows) p.row(new Row(icon, r[0], r[1]).tag("Active"));
            }
        };
        if (onlyInst != null) s.only(onlyInst);
        add(s.inMenu());
    }

    static void register() {
        add(new Screen("messages", "communication", "ATSPH", "speech", "Messages") {
            @Override public void build(Page p, String arg) {
                List<Row> rows = new ArrayList<>();
                for (Chat c : Db.chats) if (chat(c.id) != null) rows.add(new Row("speech", c.with, c.messages.get(c.messages.size() - 1)[1]).tone("purple").go("thread", c.id));
                p.list(rows, "Search messages", false, "No conversations");
            }
        }.inMenu());
        add(new Screen("thread", "communication", "ATSPH", "speech", "Conversation") {
            @Override public void build(final Page p, String id) {
                final Chat c = chat(id);
                if (c == null) { p.empty("Conversation not found"); return; }
                p.note(c.with + " · Only authorised participants can see this.");
                for (String[] m : c.messages) {
                    boolean mine = m[0].equals(Session.code());
                    TextView t = Ui.text(p.act, m[1] + "\n" + m[2], 12, mine ? Ui.WHITE : Ui.INK, "regular");
                    t.setLineSpacing(0, 1.3f);
                    t.setPadding(p.dp(14), p.dp(10), p.dp(14), p.dp(10));
                    t.setBackground(Ui.round(mine ? Ui.BRAND : Ui.WHITE, p.dp(18)));
                    t.setMaxWidth(p.dp(280));
                    LinearLayout.LayoutParams lp = Ui.lp(-2, -2);
                    lp.gravity = mine ? Gravity.RIGHT : Gravity.LEFT;
                    t.setLayoutParams(lp);
                    p.add(t, 8);
                }
                new Form(p).text("msg", "Type a message", true, "").submit("Send", false, new Form.Submit() {
                    @Override public void ok(Form f) { c.msg(Session.code(), f.get("msg"), "Now"); p.act.refresh(); }
                });
            }
        });

        add(new Screen("academic-calendar", "communication", "ATSPH", "date", "Academic Calendar") {
            @Override public void build(Page p, String arg) {
                List<String[]> items = new ArrayList<>();
                for (String[] h : Db.HOLIDAYS) items.add(s(h[0], h[1], "Holiday", "sparkles"));
                for (String[] e : Db.EXAMS) items.add(s(e[0], e[1] + " exam", "Exam", "memo"));
                items.add(s("15 Jan 2027", "Annual Sports Day", "Event", "trophy"));
                Collections.sort(items, new Comparator<String[]>() {
                    @Override public int compare(String[] a, String[] b) { return Long.compare(time(a[0]), time(b[0])); }
                });
                for (String[] i : items) p.row(new Row(i[3], i[1], i[0]).tag(i[2], "purple").tone("purple"));
            }
        }.inMenu());

        add(new Screen("users", "communication", "A", "family", "User Management") {
            @Override public void build(Page p, String arg) {
                List<Row> rows = new ArrayList<>();
                for (User u : Db.users) rows.add(new Row(u.role.equals("Teacher") ? "woman-teacher" : u.role.equals("Parent") ? "family" : "boy", u.name, u.role + " · " + u.scope)
                        .tag(u.active ? "Active" : "Disabled").go("user", u.id));
                p.list(rows, "Search users", true, "No users");
                p.button("＋ Create account", "role-map");
            }
        }.inMenu());
        add(new Screen("user", "communication", "A", "admin", "Account Detail") {
            @Override public void build(final Page p, String id) {
                final User u = user(id);
                if (u == null) { p.empty("Account not found"); return; }
                p.banner(u.name, u.role, "admin", "purple", u.active ? "Active" : "Disabled");
                p.kv("Role", u.role, "Scope", u.scope, "Last login", u.active ? "25 Dec 2026, 09:14" : "02 Aug 2026", "Failed attempts", "0");
                p.button("Edit role mapping", "role-map", u.id);
                p.pair(p.buttonView("Reset password", "light", new Runnable() {
                    @Override public void run() { p.act.confirm("Reset password?", "A reset link/OTP will be sent to the user.", "Reset", say(p, "Reset sent (demo)")); }
                }), p.buttonView(u.active ? "Deactivate" : "Activate", u.active ? "danger" : "ok", new Runnable() {
                    @Override public void run() {
                        p.act.confirm((u.active ? "Deactivate" : "Activate") + " account?", u.name, "Confirm",
                                new Runnable() { @Override public void run() { u.active = !u.active; p.act.refresh(); } });
                    }
                }));
            }
        });
        add(new Screen("role-map", "communication", "A", "lock", "Role & Permission Mapping") {
            @Override public void build(final Page p, String id) {
                final User u = user(id);
                p.banner(u != null ? "Edit mapping" : "Create account", "Role decides what the user can see", "lock", "purple");
                new Form(p).text("name", "Full name", true, u == null ? "" : u.name).select("role", "Role", Session.roles(), u == null ? null : u.role)
                        .text("scope", word("Assigned class / subject / child", "Assigned course / subject / department"), true, u == null ? "" : u.scope)
                        .submit("Save", new Form.Submit() {
                    @Override public void ok(Form f) {
                        if (u == null) {
                            for (User x : Db.users) if (x.name.equalsIgnoreCase(f.get("name"))) { f.error("name", "Duplicate account"); return; }
                            Db.users.add(new User(uid("a"), f.get("name"), f.get("role"), f.get("scope"), true));
                        } else { u.name = f.get("name"); u.role = f.get("role"); u.scope = f.get("scope"); }
                        p.act.replace("users", null); p.act.toast("Saved");
                    }
                });
            }
        }.inMenu());

        add(new Screen("certificates", "communication", "ASPH", "scroll", "Certificates") {
            @Override public void build(final Page p, String arg) {
                List<Row> rows = new ArrayList<>();
                for (Request c : Session.mine(Db.certs)) rows.add(new Row("scroll", c.type, c.who).tag(c.status).go("certificate", c.id));
                p.rows(rows, "No certificates");
                if (is("H")) return;
                p.section("Request certificate");
                Form f = new Form(p);
                if (is("A")) f.select("who", "Student", array(names(Session.allStudents())), null);
                f.select("type", "Certificate", s("Bonafide Certificate", "Leaving Certificate", "Character Certificate"), null).text("why", "Purpose", true, "")
                        .submit("Request", new Form.Submit() {
                    @Override public void ok(Form f) {
                        String who = f.get("who").isEmpty() ? Session.me().name : f.get("who");
                        Db.certs.add(0, new Request(uid("t"), who, f.get("type"), f.get("why"), "Pending"));
                        p.act.refresh(); p.act.toast("Certificate requested");
                    }
                });
            }
        }.inMenu());
        add(new Screen("certificate", "communication", "ASPH", "scroll", "Certificate") {
            @Override public void build(Page p, String id) {
                Request c = find(Session.mine(Db.certs), id);
                if (c == null) { p.empty("Certificate not found"); return; }
                p.banner(c.type, c.who, "scroll", "purple", c.status);
                p.kv("Issued by", Session.instName(), "Status", c.status, "Audit", "Requested → " + c.status);
                if (c.status.equals("Approved")) p.button("Download / Print", say(p, "Demo: certificate download requested"));
                if (is("A") && c.status.equals("Pending")) approve(p, c);
            }
        });

        service("transport", "Transport", "bus", "school", new String[][]{{"Route 1 · Station Road", "Bus MH12 AB 1234 · 7:15 AM"}, {"Route 2 · Lake View", "Bus MH12 CD 5678 · 7:30 AM"}});
        service("library", "Library", "books", null, new String[][]{{"Wings of Fire", "Issued · Return by 05 Jan 2027"}, {"Mathematics Reference", "Available"}});
        service("hostel", "Hostel", "bed", "college", new String[][]{{"Block A · Room 12", "2 residents"}, {"Block B · Room 04", "3 residents"}});

        add(new Screen("settings", "communication", "A", "gear", "Institution Settings") {
            @Override public void build(final Page p, String arg) {
                p.banner("Settings", Session.instName(), "gear", "purple");
                Form f = new Form(p);
                f.text("name", "Institution name", true, Session.instName()).email("email", "Email").phone("phone", "Mobile", false, "")
                        .select("year", "Academic year", s("2026-2027", "2027-2028"), Session.year).number("th", "Attendance threshold %", true, "" + Session.threshold, 100)
                        .check("notify", "Push notifications", true).check("export", "Allow export of reports", true);
                if (!school()) f.check("hod", "HOD can see department fee totals", Session.hodFees);
                f.submit("Save settings", new Form.Submit() {
                    @Override public void ok(Form f) {
                        if (school()) Session.schoolName = f.get("name"); else Session.collegeName = f.get("name");
                        Session.year = f.get("year"); Session.threshold = f.num("th");
                        if (!school()) Session.hodFees = f.isOn("hod");
                        p.act.back(); p.act.toast("Settings saved");
                    }
                });
                p.row(new Row("ruler", "Grading rules", "Grade bands and points").go("grade-setup"));
            }
        }.inMenu());
        add(new Screen("report-centre", "communication", "AH", "chart", "Reports / Export Centre") {
            @Override public void build(Page p, String arg) {
                for (String[] x : new String[][]{{"student-reports", "student", "Admission & strength"}, {"attendance-reports", "calendar", "Attendance"}, {"fee-reports", "money", "Fees"},
                        {"submission-reports", "books", hw() + " submissions"}, {"exam-reports", "memo", "Exam performance"}, {"workload", "clock", "Workload"}})
                    if (can(x[0])) p.row(new Row(x[1], x[2], "View and export").tag("Open", "blue").go(x[0]));
            }
        }.inMenu());
    }
}
