package com.eduerp.app.screens;

import com.eduerp.app.data.*;
import com.eduerp.app.data.Models.*;
import com.eduerp.app.ui.*;
import java.util.ArrayList;
import java.util.List;
import static com.eduerp.app.screens.Kit.*;
import static com.eduerp.app.screens.Registry.add;

/** Model 5 - Homework / Assignments and Notices. */
final class HomeworkScreens {
    private HomeworkScreens() {}

    private static String state(Task t) {
        if (!is("SP")) return t.state;
        return t.subStatus != null ? t.subStatus : t.state.equals("Closed") ? "Overdue" : "Pending";
    }
    private static Task findTask(String id) {
        for (Task t : Db.tasks) if (t.id.equals(id) && (!is("SP") || !t.state.equals("Draft"))) return t;
        return null;
    }
    private static Notice notice(String id) { for (Notice n : Session.notices()) if (n.id.equals(id)) return n; return null; }

    static void register() {
        add(new Screen("task-list", "homework", "ATSPH", "books", "Homework List") {
            @Override public String title() { return hw() + " List"; }
            @Override public void build(Page p, String arg) {
                if (is("P")) childPicker(p);
                List<Row> rows = new ArrayList<>();
                for (Task t : Db.tasks) if (findTask(t.id) != null) rows.add(new Row("books", t.title, t.subject + " · Due " + t.due).tag(state(t)).tone("pink").go("task", t.id));
                p.list(rows, "Search " + hw().toLowerCase(), true, "Nothing yet");
                if (can("task-create")) p.button("＋ Create " + hw(), "task-create");
            }
        }.inMenu());

        add(new Screen("task", "homework", "ATSPH", "books", "Homework Detail") {
            @Override public String title() { return hw() + " Detail"; }
            @Override public void build(final Page p, String id) {
                final Task t = findTask(id);
                if (t == null) { p.empty("Not found"); return; }
                p.banner(t.title, t.subject + " · Due " + t.due, "books", "pink", state(t));
                p.paragraph(t.body);
                if (!t.file.isEmpty()) p.row(new Row("page", t.file, "Tap to download attachment").tag("Download", "blue").click(say(p, "Demo: downloading " + t.file)));
                if (is("S")) {
                    if (t.subStatus != null) p.button("View submission status", "submission", t.id);
                    else if (t.state.equals("Published")) p.button("Submit work", "submit", t.id);
                    else p.note("Submission is closed.", "red");
                }
                if (is("P")) p.lightButton("Submission status", p.nav("submission", t.id));
                if (is("AT")) {
                    if (t.state.equals("Draft")) p.button("Publish now", new Runnable() { @Override public void run() { t.state = "Published"; p.act.refresh(); p.act.toast("Published"); } });
                    else {
                        p.button("Submissions", "submissions");
                        if (t.state.equals("Published")) p.add(p.buttonView("Close", "danger", new Runnable() {
                            @Override public void run() {
                                p.act.confirm("Close submissions?", "Students will not be able to submit after closing.", "Close",
                                        new Runnable() { @Override public void run() { t.state = "Closed"; p.act.refresh(); } });
                            }
                        }), 12);
                    }
                }
            }
        });

        add(new Screen("task-create", "homework", "AT", "pencil", "Create Homework") {
            @Override public String title() { return "Create " + hw(); }
            @Override public void build(final Page p, String arg) {
                p.banner(title(), "Choose audience and publish", "pencil", "pink");
                Form f = new Form(p);
                groupFields(f, "", "");
                f.info("Audience", word("Students and parents of the selected class / division", "Students of the selected course / semester"))
                        .select("subject", "Subject", school() ? s("Mathematics", "English", "Science") : s("Data Structures", "DBMS", "Mathematics"), null)
                        .text("title", "Title", true, "").area("body", "Instructions", true, "").file("file", "Attachment", false)
                        .date("due", "Due date", true, "").select("state", "Save as", s("Published", "Draft"), null).submit("Save", new Form.Submit() {
                    @Override public void ok(Form f) {
                        if (f.get("due").compareTo(Db.TODAY) < 0) { f.error("due", "Due date cannot be in the past"); return; }
                        Db.tasks.add(0, new Task(uid("h"), f.get("title"), f.get("subject"), date(f.get("due")), f.get("body"), f.get("file"), f.get("state")));
                        p.act.replace("task-list", null); p.act.toast(f.get("state").equals("Draft") ? "Draft saved" : "Published");
                    }
                });
            }
        }.inMenu());

        add(new Screen("submit", "homework", "S", "outbox", "Submit Work") {
            @Override public void build(final Page p, String id) {
                final Task t = findTask(id);
                if (t == null || t.subStatus != null || !t.state.equals("Published")) { p.empty("Submission not available"); return; }
                p.banner(t.title, "Submit text or a file", "outbox", "pink");
                new Form(p).area("text", "Your answer", false, "").file("file", "Upload file", false).submit("Submit", new Form.Submit() {
                    @Override public void ok(Form f) {
                        if (f.get("text").isEmpty() && f.get("file").isEmpty()) { f.error("text", "Write an answer or attach a file"); return; }
                        t.submitted(f.get("text").isEmpty() ? f.get("file") : f.get("text"), date(Db.TODAY), "Submitted", "");
                        p.act.replace("submission", t.id); p.act.toast("Submitted");
                    }
                });
            }
        });
        add(new Screen("submission", "homework", "ATSPH", "inbox", "Submission Receipt") {
            @Override public void build(Page p, String id) {
                Task t = findTask(id);
                if (t == null) { p.empty("Not found"); return; }
                p.banner(t.title, Session.me().name, "inbox", "pink", t.subStatus == null ? "Pending" : t.subStatus);
                if (t.subStatus == null) p.empty("Not submitted yet");
                else p.kv("Receipt no.", "SUB-" + t.id.toUpperCase(), "Submitted on", t.subAt, "Status", t.subStatus, "Work", t.subText,
                        "Feedback", t.feedback.isEmpty() ? "Not reviewed yet" : t.feedback);
            }
        });
        add(new Screen("submissions", "homework", "ATH", "inbox", "Submissions") {
            @Override public void build(Page p, String arg) {
                List<Row> rows = new ArrayList<>();
                for (Task t : Db.tasks) if (t.subStatus != null)
                    rows.add(new Row("boy", Session.me().name + " · " + t.title, "Submitted " + t.subAt).tag(t.subStatus).go(is("H") ? "submission" : "review", t.id));
                p.list(rows, "Search", true, "No submissions yet");
            }
        }.inMenu());
        add(new Screen("review", "homework", "AT", "memo", "Review & Feedback") {
            @Override public void build(final Page p, String id) {
                final Task t = findTask(id);
                if (t == null || t.subStatus == null) { p.empty("Nothing to review"); return; }
                p.banner(t.title, Session.me().name, "memo", "pink", t.subStatus);
                p.paragraph(t.subText);
                p.section("Feedback");
                new Form(p).area("feedback", "Comments", true, t.feedback).number("marks", "Marks out of 10", false, "", 10).submit("Send feedback", new Form.Submit() {
                    @Override public void ok(Form f) {
                        t.feedback = f.get("feedback") + (f.get("marks").isEmpty() ? "" : " (" + f.get("marks") + "/10)");
                        t.subStatus = "Reviewed";
                        p.act.back(); p.act.toast("Feedback sent");
                    }
                });
            }
        });

        add(new Screen("notices", "homework", "ATSPH", "megaphone", "Notices") {
            @Override public String title() { return word("Notices", "Circulars"); }
            @Override public void build(Page p, String arg) {
                List<Row> rows = new ArrayList<>();
                for (Notice n : Session.notices()) rows.add(new Row(n.icon, n.title, n.date + " · " + n.audience).tag(n.read ? "Read" : "New").tone("pink").go("notice", n.id));
                p.list(rows, "Search notices", true, "No notices");
                if (can("notice-create")) p.button("＋ Publish notice", "notice-create");
            }
        }.inMenu());
        add(new Screen("notice", "homework", "ATSPH", "megaphone", "Notice Detail") {
            @Override public void build(final Page p, String id) {
                final Notice n = notice(id);
                if (n == null) { p.empty("Notice not found"); return; }
                p.banner(n.title, n.date + " · " + n.audience, n.icon, "pink");
                p.paragraph(n.body);
                if (is("SP") && !n.read) p.button("I have read this", new Runnable() { @Override public void run() { n.read = true; p.act.refresh(); p.act.toast("Acknowledged"); } });
                if (is("ATH")) p.lightButton("Read receipts", p.nav("receipts", n.id));
            }
        });
        add(new Screen("notice-create", "homework", "ATH", "speech", "Publish Notice") {
            @Override public void build(final Page p, String arg) {
                p.banner("Publish notice", "Announcement / circular", "megaphone", "pink");
                String group = word("Class 5-A", "B.Sc. CS Sem III");
                String[] audience = is("A") ? s("Everyone", "Students & Parents", "Staff", group) : is("H") ? s("Computer Science department") : s(group);
                new Form(p).text("title", "Title", true, "").area("body", "Message", true, "").select("audience", "Audience", audience, null)
                        .file("file", "Attachment", false).date("publish", "Publish date", true, Db.TODAY).date("expiry", "Expiry date", false, "")
                        .submit("Publish", new Form.Submit() {
                    @Override public void ok(Form f) {
                        if (!f.get("expiry").isEmpty() && f.get("expiry").compareTo(f.get("publish")) < 0) { f.error("expiry", "Expiry must be after publish date"); return; }
                        Db.notices.add(0, new Notice(uid("n"), f.get("title"), f.get("body"), date(f.get("publish")), f.get("audience"), "megaphone"));
                        p.act.replace("notices", null); p.act.toast("Notice published");
                    }
                });
            }
        }.inMenu());
        add(new Screen("receipts", "homework", "ATH", "handshake", "Read Receipts") {
            @Override public void build(Page p, String arg) {
                p.bars(new String[][]{{"Read", "68"}, {"Not read", "32"}});
                int i = 0;
                for (Student x : Session.roster()) p.row(new Row(x.icon, x.name, x.guardian).tag(i++ % 3 == 2 ? "Pending" : "Read"));
            }
        }.inMenu());
        add(new Screen("holidays", "homework", "ATSPH", "sparkles", "Holiday Calendar") {
            @Override public void build(Page p, String arg) {
                for (String[] h : Db.HOLIDAYS) p.row(new Row("date", h[1], h[0]).tag("Holiday", "orange").tone("orange"));
            }
        }.inMenu());
        add(new Screen("materials", "homework", "ATSPH", "openfolder", "Study Material") {
            @Override public String title() { return word("Study Material", "Course Material"); }
            @Override public void build(final Page p, String arg) {
                List<Row> rows = new ArrayList<>();
                for (String[] m : Db.materials) rows.add(new Row("openfolder", m[0], m[1]).go("material", m[0]));
                p.list(rows, "Search material", false, "No material");
                if (is("AT")) {
                    p.section("Upload material");
                    new Form(p).text("title", "Title", true, "").file("file", "File", true).submit("Upload", new Form.Submit() {
                        @Override public void ok(Form f) { Db.materials.add(0, new String[]{f.get("title"), "New · " + f.get("file")}); p.act.refresh(); p.act.toast("Material uploaded"); }
                    });
                }
            }
        }.inMenu());
        add(new Screen("material", "homework", "ATSPH", "openfolder", "Material Detail") {
            @Override public void build(Page p, String title) {
                for (String[] m : Db.materials) {
                    if (!m[0].equals(title)) continue;
                    p.banner(m[0], m[1], "openfolder", "pink");
                    p.kv("Audience", word("Class 5-A", "B.Sc. CS Sem III"), "Shared by", word("Amit Deshmukh", "Dr. Neha Joshi"));
                    p.button("Download", say(p, "Demo: downloading " + m[0]));
                    return;
                }
                p.empty("Not found");
            }
        });
        add(new Screen("submission-reports", "homework", "ATH", "chart", "Submission Reports") {
            @Override public void build(Page p, String arg) {
                p.bars(school() ? new String[][]{{"Mathematics", "82"}, {"English", "91"}, {"Science", "74"}}
                        : new String[][]{{"Data Structures", "86"}, {"DBMS", "79"}, {"Mathematics", "64"}});
                export(p);
            }
        }.inMenu());
    }
}
