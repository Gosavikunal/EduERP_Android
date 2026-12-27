package com.eduerp.app.screens;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.widget.ProgressBar;
import com.eduerp.app.data.*;
import com.eduerp.app.data.Models.*;
import com.eduerp.app.ui.*;
import java.util.ArrayList;
import java.util.List;
import static com.eduerp.app.screens.Kit.*;
import static com.eduerp.app.screens.Registry.add;

/** Model 1 - login, role dashboards, profile, notifications and system states. */
final class AuthScreens {
    private AuthScreens() {}

    private static void state(final String id, final String icon, final String title, final String text, final String button) {
        add(new Screen(id, "", "", icon, title) {
            @Override public void build(final Page p, String arg) {
                p.bigState(icon, title, text);
                p.button(button, new Runnable() {
                    @Override public void run() {
                        if (id.equals("network-error")) { p.act.back(); p.act.toast("Connected again"); }
                        else if (id.equals("access-denied") && Session.loggedIn) p.act.go("dashboard", null);
                        else p.act.logout();
                    }
                });
            }
        }.noLogin());
    }

    private static boolean checkPassword(Form f) {
        if (f.get("np").length() < 8) { f.error("np", "Use at least 8 characters"); return false; }
        if (!f.get("np").equals(f.get("cp"))) { f.error("cp", "Passwords do not match"); return false; }
        return true;
    }

    static void register() {
        add(new Screen("splash", "", "", "cap", "EduERP") {
            @Override public void build(Page p, String arg) {
                p.bigState("cap", "EduERP", "School & College ERP");
                p.button("Get started →", "welcome");
            }
        }.noLogin());

        add(new Screen("welcome", "", "", "school", "Choose portal") {
            @Override public void build(final Page p, String arg) {
                p.stage();
                p.lead("One smart app for\nSchool & College", "Choose your portal to continue");
                p.choose("school", "School ERP", "Classes · Divisions · Parents", "blue",
                        new Runnable() { @Override public void run() { p.act.chooseInstitution("school"); } });
                p.choose("college", "College ERP", "Courses · Departments · Semesters", "purple",
                        new Runnable() { @Override public void run() { p.act.chooseInstitution("college"); } });
            }
        }.noLogin());

        add(new Screen("institution", "", "", "school", "Institution") {
            @Override public void build(final Page p, String arg) {
                p.banner("Find your institution", "Enter the code given by your institution", Session.instIcon(), "purple");
                new Form(p).plain("code", "Institution code", true, Session.instCode()).submit("Continue →", new Form.Submit() {
                    @Override public void ok(Form f) {
                        if (!f.get("code").equalsIgnoreCase(Session.instCode())) f.error("code", "Institution not found. Demo code: " + Session.instCode());
                        else p.act.go("login", null);
                    }
                });
            }
        }.noLogin());

        add(new Screen("login", "", "", "lock", "Login") {
            @Override public void build(final Page p, String arg) {
                p.banner("Welcome back!", Session.instName(), "lock", "purple");
                new Form(p).plain("user", "Username / Mobile", true, "admin").password("pass", "Password", "admin123")
                        .submit("Login securely →", new Form.Submit() {
                    @Override public void ok(Form f) {
                        // TODO API: replace this demo check with ApiClient.post("auth/login", ...)
                        if (f.get("user").equals("disabled")) p.act.replace("account-disabled", null);
                        else if (!f.get("user").equals("admin") || !f.get("pass").equals("admin123")) f.error("pass", "Incorrect username or password");
                        else { p.act.clearHistory(); p.act.replace("roles", null); }
                    }
                });
                p.link("Forgot password?", "forgot");
                p.hint("Demo: admin / admin123");
            }
        }.noLogin());

        add(new Screen("forgot", "", "", "key", "Forgot password") {
            @Override public void build(final Page p, String arg) {
                p.banner("Forgot password", "We will send an OTP to your registered mobile", "key", "blue");
                new Form(p).phone("mobile", "Mobile number", true, "").submit("Send OTP", new Form.Submit() {
                    @Override public void ok(Form f) { p.act.toast("Demo OTP is 123456"); p.act.go("otp", null); }
                });
            }
        }.noLogin());
        add(new Screen("otp", "", "", "envelope", "Verify OTP") {
            @Override public void build(final Page p, String arg) {
                p.banner("Verify OTP", "Enter the 6 digit code", "envelope", "blue");
                new Form(p).number("otp", "OTP", true, "").submit("Verify", new Form.Submit() {
                    @Override public void ok(Form f) {
                        if (f.get("otp").equals("123456")) p.act.go("reset", null); else f.error("otp", "Wrong OTP. Demo OTP is 123456");
                    }
                });
            }
        }.noLogin());
        add(new Screen("reset", "", "", "lock", "New password") {
            @Override public void build(final Page p, String arg) {
                p.banner("Set new password", "Choose a strong password", "lock", "green");
                new Form(p).password("np", "New password", "").password("cp", "Confirm new password", "").submit("Reset password", new Form.Submit() {
                    @Override public void ok(Form f) {
                        if (checkPassword(f)) { p.act.clearHistory(); p.act.replace("login", null); p.act.toast("Password reset. Please login."); }
                    }
                });
            }
        }.noLogin());

        add(new Screen("roles", "", "", "family", "Choose role") {
            @Override public void build(Page p, String arg) {
                p.lead("Choose your role", "This demo account has all verified roles");
                String[] tones = {"blue", "purple", "orange", "green"};
                List<String[]> t = new ArrayList<>();
                int i = 0;
                for (String r : Session.roles()) t.add(s(Session.roleIcon(r), r, tones[i++], "role:" + r));
                p.tiles(t);
            }
        }.noLogin());

        state("session-expired", "hourglass", "Session expired", "Please login again to continue.", "Login again");
        state("access-denied", "lock", "Access denied", "Your role cannot open this screen.", "Back to home");
        state("account-disabled", "warning", "Account disabled", "Contact your institution administrator.", "Back to login");
        state("network-error", "warning", "No connection", "Check your internet connection and try again.", "Retry");

        add(new Screen("dashboard", "", "ATSPH", "home", "Dashboard") {
            @Override public void build(Page p, String arg) { dashboard(p); }
        });

        add(new Screen("profile", "", "ATSPH", "admin", "My Profile") {
            @Override public void build(final Page p, String arg) {
                p.banner(Session.personName(), Session.role + " · " + Session.instName(), Session.roleIcon(Session.role), "purple");
                String scope = is("A") ? "Whole institution" : is("T") ? word("Class 5-A", "B.Sc. CS") : is("S") ? "Own records" : is("P") ? "Linked children" : "Computer Science department";
                p.kv("Username", "admin", "Role", Session.role, "Academic year", Session.year, "Scope", scope);
                if (is("S")) p.row(new Row("idcard", "My student profile", "Academic, guardian, documents").go("student-profile", Session.meId()));
                p.row(new Row("key", "Change password", "Update your login password").go("password"));
                p.row(new Row("bell", "Notifications", "Alerts and updates").go("notifications"));
                p.row(new Row("repeat", "Switch role", "Use another verified role").go("roles"));
                if (is("A")) p.row(new Row("puzzle", "Screen states preview", "Loading, empty, error and session states").go("ui-states"));
                p.lightButton("Logout", new Runnable() { @Override public void run() { p.act.logout(); } });
            }
        });
        add(new Screen("password", "", "ATSPH", "key", "Change Password") {
            @Override public void build(final Page p, String arg) {
                p.banner("Change password", "Use at least 8 characters", "key", "blue");
                new Form(p).password("old", "Current password", "").password("np", "New password", "").password("cp", "Confirm new password", "")
                        .submit("Update password", new Form.Submit() {
                    @Override public void ok(Form f) {
                        if (!f.get("old").equals("admin123")) f.error("old", "Current password is incorrect");
                        else if (checkPassword(f)) { p.act.back(); p.act.toast("Password updated (demo)"); }
                    }
                });
            }
        });
        add(new Screen("notifications", "", "ATSPH", "bell", "Notification Centre") {
            @Override public void build(Page p, String arg) {
                p.banner("Notifications", "Everything that needs your attention", "bell", "orange");
                List<Row> rows = new ArrayList<>();
                for (Notice n : Session.notices()) rows.add(new Row(n.icon, n.title, n.date).tag(n.read ? "Read" : "Unread").go("notice", n.id));
                rows.add(new Row("calendar", "Timetable updated", "Monday, period 2").tag("Unread").go(is("P") ? "tt-class" : is("T") ? "tt-teacher" : "published-tt"));
                p.list(rows, "Search notifications", true, "No notifications");
            }
        });
        add(new Screen("ui-states", "", "A", "puzzle", "Screen States") {
            @Override public void build(Page p, String arg) {
                p.banner("Screen states", "Preview of the states every screen uses", "puzzle", "purple");
                p.row(new Row("hourglass", "Session expired", "Full screen state").go("session-expired"));
                p.row(new Row("lock", "Access denied", "Full screen state").go("access-denied"));
                p.row(new Row("warning", "Account disabled", "Full screen state").go("account-disabled"));
                p.row(new Row("warning", "Network failure / retry", "Full screen state").go("network-error"));
                p.section("Loading");
                p.add(new ProgressBar(p.act), 0);
                p.section("No data / first use");
                p.empty("No records yet. Tap \"Create\" to add the first one.");
                p.section("Save result");
                p.pair(p.buttonView("Show success", "ok", say(p, "Saved successfully")),
                       p.buttonView("Show failure", "danger", say(p, "Could not save. Please retry.")));
            }
        });
    }

    private static Row noticeRow(Notice n) {
        return new Row(n.icon, n.title, n.date + " · " + n.audience).tag(n.read ? "Read" : "New").go("notice", n.id);
    }
    private static String[] k(String icon, String value, String label, String tone, String link) { return s(icon, value, label, tone, link); }
    private static Row today(String icon, String title, String sub, String screen) { return new Row(icon, title, sub).tag("Open", "blue").go(screen); }

    private static void dashboard(final Page p) {
        List<Student> all = Session.allStudents();
        Student me = Session.me();
        int collected = 0, dues = 0, open = 0, review = 0, approvals = 0;
        for (Student x : all) { collected += x.paid; dues += x.due(); }
        for (Task t : Db.tasks) {
            if ("Submitted".equals(t.subStatus)) review++;
            if (t.state.equals("Published") && t.subStatus == null) open++;
        }
        for (Request r : Db.corrections) if (r.status.equals("Pending")) approvals++;
        for (Request r : Db.concessions) if (r.status.equals("Pending")) approvals++;
        for (Request r : Db.marks) if (r.status.equals("Pending approval")) approvals++;

        p.hero("Hello, " + Session.personName() + " 👋", Session.role + " · " + Session.instName(), Session.roleIcon(Session.role),
                "Academic Year  " + Session.year + "  ▾", new Runnable() {
            @Override public void run() {
                final String[] years = {"2025-2026", "2026-2027", "2027-2028"};
                new AlertDialog.Builder(p.act).setTitle("Academic Year").setItems(years, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) { Session.year = years[which]; p.act.refresh(); }
                }).show();
            }
        });
        if (Session.role.equals("Parent")) { p.section("Linked child"); childPicker(p); me = Session.me(); }

        List<String[]> kpi, quick;
        List<Row> today = new ArrayList<>();
        switch (Session.inst + ":" + Session.role) {
            case "school:Admin":
                kpi = list(k("student", "1,240", "Students", "blue", "student-list"), k("woman-teacher", "48", "Teachers", "purple", "users"),
                        k("school", "32", "Classes", "orange", "academic-setup"), k("trend", "96%", "Today attendance", "green", "attendance-reports"),
                        k("money", inr(collected), "Fees collected", "purple", "fees"), k("hourglass", inr(dues), "Fee dues", "orange", "pending-fees"));
                quick = list(s("admission", "plus", "Add Student"), s("attendance-reports", "chart", "Review Attendance"), s("collect", "card", "Collect Fee"),
                        s("notice-create", "megaphone", "Publish Notice"), s("exam-create", "memo", "Create Exam"));
                today.add(today("idcard", "3 admissions in review", "Documents awaiting verification", "documents"));
                today.add(today("date", "Term exam from 04 Jan", "Exam calendar", "exam-schedule"));
                today.add(today("warning", "1 timetable alert", "Teacher clash on Monday", "conflicts"));
                break;
            case "school:Teacher":
                kpi = list(k("school", "3", "My classes", "blue", "my-classes"), k("clock", "5", "Periods today", "purple", "tt-teacher"),
                        k("hourglass", "1", "Attendance pending", "orange", "mark"), k("inbox", "" + review, "To review", "pink", "submissions"));
                quick = list(s("mark", "check", "Mark Attendance"), s("task-create", "pencil", "Create Homework"), s("marks", "memo", "Enter Marks"), s("tt-teacher", "clock", "View Timetable"));
                today.add(today("ruler", "09:00 · Mathematics · 5-A", "Room A-101", "mark"));
                today.add(today("date", "Upcoming: Term exam", "04 Jan 2027", "exam-schedule"));
                break;
            case "school:Student":
                kpi = list(k("trend", me.att + "%", "My attendance", "green", "att-detail"), k("books", "" + open, "Homework due", "pink", "task-list"),
                        k("card", inr(me.due()), "Fee status", "purple", "fee-detail"), k("trophy", Db.published ? "82%" : "—", "Last result", "orange", "report-card"));
                quick = list(s("task-list", "books", "View Homework"), s("task-list", "outbox", "Submit Work"), s("att-detail", "calendar", "Attendance"), s("report-card", "trophy", "Result"));
                today.add(today("clock", "Next class: Mathematics", "09:00 · A-101", "tt-class"));
                today.add(today("date", "Next exam: Mathematics", "04 Jan 2027", "exam-schedule"));
                break;
            case "school:Parent":
                List<Request> leave = Session.mine(Db.leaves);
                kpi = list(k("trend", me.att + "%", "Attendance", "green", "att-detail"), k("card", inr(me.due()), "Fee due", "purple", "fee-detail"),
                        k("books", "" + open, "Homework due", "pink", "task-list"), k("door", leave.isEmpty() ? "None" : leave.get(0).status, "Leave status", "orange", "leaves"));
                quick = list(s("fee-detail", "card", "Pay Fees"), s("att-detail", "calendar", "View Attendance"), s("messages", "envelope", "Contact School"), s("pay-history", "receipt", "Receipts"));
                today.add(today("date", "Exam schedule", "Mathematics on 04 Jan", "exam-schedule"));
                today.add(today("trophy", "Published results", "Term 1 report card", "report-card"));
                break;
            case "college:Admin":
                kpi = list(k("student", "3,560", "Students", "blue", "student-list"), k("man-teacher", "120", "Faculty", "purple", "users"),
                        k("college", "12", "Departments", "orange", "academic-setup"), k("books", "42", "Courses", "pink", "academic-setup"),
                        k("trend", "88%", "Sem attendance", "green", "attendance-reports"), k("money", inr(collected), "Fees collected", "purple", "fees"));
                quick = list(s("admission", "plus", "Add Student"), s("academic-setup", "books", "Create Course"), s("fee-structure", "clipboard", "Fee Setup"), s("exam-setup", "memo", "Exam Setup"));
                today.add(today("idcard", "6 admissions in review", "Enrollment queue", "documents"));
                today.add(today("memo", "Exam progress 62%", "Mark entry status", "approvals"));
                today.add(today("warning", "1 timetable conflict", "Lab 1 · Monday", "conflicts"));
                break;
            case "college:Faculty":
                kpi = list(k("clock", "4", "Lectures today", "blue", "tt-teacher"), k("books", "3", "Subjects", "purple", "my-classes"),
                        k("hourglass", "1", "Attendance pending", "orange", "mark"), k("inbox", "" + review, "Submissions", "pink", "submissions"));
                quick = list(s("mark", "check", "Take Attendance"), s("task-create", "pencil", "Create Assignment"), s("marks", "memo", "Enter Marks"));
                today.add(today("ruler", "09:00 · Data Structures · Lecture", "B.Sc. CS Sem III · A-101", "mark"));
                today.add(today("microscope", "11:15 · DS Practical", "Lab 1", "mark"));
                break;
            case "college:Student":
                kpi = list(k("trend", me.att + "%", "Attendance", "green", "att-detail"), k("books", "" + open, "Assignments due", "pink", "task-list"),
                        k("trophy", "8.6", "CGPA", "orange", "sgpa"), k("card", inr(me.due()), "Fee due", "purple", "fee-detail"));
                quick = list(s("att-detail", "calendar", "View Attendance"), s("task-list", "outbox", "Submit Assignment"), s("sgpa", "trophy", "Result"));
                today.add(today("warning", "Low attendance: Mathematics 68%", "Minimum required " + Session.threshold + "%", "att-detail"));
                today.add(today("date", "Semester exam 04 Jan", "Exam schedule", "exam-schedule"));
                break;
            default:
                kpi = list(k("student", "420", "Dept. students", "blue", "department"), k("man-teacher", "14", "Dept. faculty", "purple", "department"),
                        k("trend", "87%", "Sem attendance", "green", "attendance-reports"), k("warning", "" + low().size(), "Low attendance", "red", "low"),
                        k("memo", "62%", "Exam completion", "orange", "exam-reports"), k("clock", "" + approvals, "Approvals", "pink", "approvals"));
                quick = list(s("attendance-reports", "chart", "Review Attendance"), s("department-reports", "clipboard", "Department Reports"), s("approvals", "check", "Approvals"));
                today.add(today("warning", "1 timetable conflict", "Lab 1 · Monday", "conflicts"));
                today.add(today("man-teacher", "Faculty workload", "Average 16 hrs / week", "workload"));
        }
        p.stats(kpi);
        p.section("Quick Actions");
        p.quick(quick);
        p.section("Today & Upcoming");
        p.rows(today);
        p.section("Recent Notices", "See all", p.nav("notices", null));
        List<Notice> n = Session.notices();
        for (int i = 0; i < Math.min(2, n.size()); i++) p.row(noticeRow(n.get(i)));
    }
}
