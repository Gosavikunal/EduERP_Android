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

/** Model 2 - Student Management. */
final class StudentScreens {
    private StudentScreens() {}
    private static final String[] STEPS = {"Basic details", "Academic details", "Guardian details", "Documents", "Review & save"};
    private static final Map<String, String> draft = new HashMap<>();

    private static String d(String k, String fallback) { return draft.containsKey(k) ? draft.get(k) : fallback; }

    static void register() {
        add(new Screen("student-list", "students", "ATH", "idcard", "Student List") {
            @Override public String title() { return is("T") ? "My Roster" : is("H") ? "Department Students" : "Student List"; }
            @Override public void build(Page p, String arg) {
                List<String> groups = of("All");
                for (Student x : Session.roster()) if (!groups.contains(x.group)) groups.add(x.group);
                String g = p.tabs("group", groups);
                List<Row> rows = new ArrayList<>();
                for (Student x : Session.roster()) if (g.equals("All") || x.group.equals(g)) rows.add(studentRow(x));
                p.list(rows, "Search name or number", true, "No students");
                if (can("admission")) p.button("＋ New Admission", "admission");
            }
        }.inMenu());

        add(new Screen("student-profile", "students", "ATSPH", "idcard", "Student Profile") {
            @Override public void build(Page p, String id) {
                Student found = Session.roster().get(0);
                for (Student x : Session.roster()) if (x.id.equals(id)) found = x;
                final Student st = is("SP") ? Session.me() : found;
                p.banner(st.name, st.group + " · " + st.adm, st.icon, "blue");
                String tab = p.tabs("ptab", of("Overview", "Academic", "Guardian", "Documents", "History"));
                switch (tab) {
                    case "Overview":
                        p.kv("Name", st.name, "Gender", st.gender, "Date of birth", date(st.dob), "Status", st.status, "Attendance", st.att + "%");
                        p.row(new Row("calendar", "Attendance", "Open linked records").go("att-detail", st.id));
                        if (can("fee-detail")) p.row(new Row("card", "Fees", "Open linked records").go("fee-detail", st.id));
                        p.row(new Row("books", hw(), "Open linked records").go("task-list"));
                        p.row(new Row("trophy", "Results", "Open linked records").go(word("report-card", "sgpa")));
                        break;
                    case "Academic":
                        p.kv("Academic year", Session.year, word("Class / Division", "Course / Semester"), st.group, "Roll no.", st.roll, word("Admission no.", "Enrollment no."), st.adm);
                        break;
                    case "Guardian":
                        p.kv("Parent / Guardian", st.guardian, "Mobile", is("T") ? "•••••• (restricted)" : st.phone, "Verified link", "Yes");
                        break;
                    case "Documents": {
                        List<Row> rows = new ArrayList<>();
                        for (Request doc : Db.docs) if (doc.who.equals(st.name))
                            rows.add(new Row("folder", doc.type, "Tap to download").tag(doc.status).click(say(p, "Demo: downloading " + doc.type)));
                        p.rows(rows, "No documents uploaded");
                        break;
                    }
                    default:
                        p.row(new Row("school", "Admitted", "June 2026 · " + st.adm).tag("Approved"));
                        p.row(new Row("rocket", word("Promoted to Class " + st.group.substring(0, 1), "Moved to current semester"), "Promotion history").tag("Approved"));
                }
                if (can("admission")) p.pair(p.buttonView("Edit", "light", p.nav("edit-student", st.id)), p.buttonView("Assign Fee", "", p.nav("assign-individual", st.id)));
                else if (!is("H")) p.lightButton("Request correction", p.nav("edit-student", st.id));
            }
        });

        add(new Screen("edit-student", "students", "ATSP", "pencil", "Edit Student") {
            @Override public String title() { return is("A") ? "Edit Student" : "Correction Request"; }
            @Override public void build(final Page p, String id) {
                final Student st = is("SP") ? Session.me() : Session.student(id);
                p.banner(st.name, is("A") ? "Update student master record" : "Admin will verify before changing", "pencil", "blue");
                Form f = new Form(p);
                if (is("A")) f.text("name", "Full name", true, st.name).text("guardian", "Parent / Guardian", true, st.guardian).phone("phone", "Mobile number", true, st.phone);
                else f.select("field", "What is incorrect?", s("Name spelling", "Date of birth", "Guardian contact", "Address", "Other"), null)
                        .text("value", "Correct value", true, "").area("reason", "Reason", true, "");
                f.submit(is("A") ? "Save changes" : "Send request", new Form.Submit() {
                    @Override public void ok(Form f) {
                        if (is("A")) { st.name = f.get("name"); st.guardian = f.get("guardian"); st.phone = f.get("phone"); }
                        else Db.editRequests.add(new Request(uid("e"), st.name, f.get("field"), f.get("value"), "Pending"));
                        p.act.back(); p.act.toast(is("A") ? "Student updated" : "Correction request sent");
                    }
                });
            }
        });

        add(new Screen("admission", "students", "A", "plus", "New Admission") {
            @Override public void build(final Page p, String arg) {
                final int n = arg == null ? 0 : Integer.parseInt(arg);
                if (n == 0 && !p.act.inHistory("admission")) draft.clear();
                p.banner("New Admission", STEPS[n], "student", "blue");
                p.note("Step " + (n + 1) + " of 5 · " + STEPS[n], "purple");
                if (n == 4) { review(p); return; }
                Form f = new Form(p);
                if (n == 0) f.text("name", "Full name", true, d("name", "")).date("dob", "Date of birth", true, d("dob", ""))
                        .select("gender", "Gender", s("Select", "Male", "Female", "Other"), d("gender", "Select")).area("address", "Address", false, d("address", ""));
                if (n == 1) {
                    f.select("year", "Academic year", s("2026-2027", "2027-2028"), d("year", null));
                    groupFields(f, "", "");
                    f.number("roll", "Roll no.", true, d("roll", "")).plain("adm", word("Admission no.", "Enrollment no."), true, d("adm", ""));
                }
                if (n == 2) f.text("guardian", "Parent / Guardian name", true, d("guardian", "")).select("relation", "Relation", s("Mother", "Father", "Guardian"), d("relation", null))
                        .phone("phone", "Mobile number", true, d("phone", "")).email("email", "Email");
                if (n == 3) f.file("birth", "Birth certificate", false).file("idproof", "ID proof", false).file("marksheet", "Previous marksheet / TC", false);
                final String[][] keys = {{"name", "dob", "gender", "address"}, {"year", "class", "div", "dept", "course", "sem", "roll", "adm"},
                        {"guardian", "relation", "phone", "email"}, {"birth", "idproof", "marksheet"}};
                f.submit("Next →", new Form.Submit() {
                    @Override public void ok(Form f) {
                        if (n == 0 && f.get("gender").equals("Select")) { f.error("gender", "This field is required"); return; }
                        if (n == 1) {
                            for (Student x : Session.allStudents()) if (x.adm.equalsIgnoreCase(f.get("adm"))) { f.error("adm", "Duplicate record: this number already exists"); return; }
                            draft.put("group", group(f));
                        }
                        for (String k : keys[n]) if (!f.get(k).isEmpty()) draft.put(k, f.get(k));
                        p.act.go("admission", String.valueOf(n + 1));
                    }
                });
            }
            private void review(final Page p) {
                int docs = 0;
                for (String k : s("birth", "idproof", "marksheet")) if (draft.containsKey(k)) docs++;
                p.kv("Name", d("name", ""), "Date of birth", date(d("dob", "")), "Gender", d("gender", ""), word("Class", "Course"), d("group", ""),
                        "Number", d("adm", ""), "Guardian", d("guardian", ""), "Mobile", d("phone", ""), "Documents", docs + " attached");
                p.pair(p.buttonView("Back", "light", new Runnable() { @Override public void run() { p.act.back(); } }),
                        p.buttonView("Save admission", "", new Runnable() {
                    @Override public void run() {
                        if (draft.isEmpty()) { p.act.toast("Already saved"); return; }
                        Student x = new Student(uid(school() ? "s" : "c"), d("name", ""), d("group", ""), d("roll", "1"), d("adm", ""),
                                d("gender", "").equals("Female") ? "girl" : "boy", 100, d("guardian", ""), 0);
                        x.phone = d("phone", ""); x.dob = d("dob", ""); x.gender = d("gender", "");
                        Session.allStudents().add(x);
                        draft.clear();
                        p.act.clearHistory();
                        p.act.replace("student-profile", x.id);
                        p.act.toast("Admission saved");
                    }
                }));
            }
        }.inMenu());

        add(new Screen("academic-setup", "students", "A", "school", "Academic Setup") {
            @Override public String title() { return word("Class & Division Setup", "Department & Course Setup"); }
            @Override public void build(final Page p, String arg) {
                final List<String[]> setup = school() ? Db.schoolSetup : Db.collegeSetup;
                for (String[] x : setup) p.row(new Row(Session.instIcon(), x[0], x[1]).tag("Active"));
                p.section("Add new");
                new Form(p).text("a", word("Class", "Department"), true, "").text("b", word("Division", "Course"), true, "")
                        .number("c", word("Capacity", "Semesters"), true, "").submit("Save setup", new Form.Submit() {
                    @Override public void ok(Form f) {
                        String title = school() ? "Class " + f.get("a") + " · " + f.get("b").toUpperCase() : f.get("a") + " · " + f.get("b");
                        for (String[] x : setup) if (x[0].equalsIgnoreCase(title)) { f.error("b", "This group already exists"); return; }
                        setup.add(new String[]{title, f.get("c") + word(" seats", " semesters")});
                        p.act.refresh(); p.act.toast("Setup saved");
                    }
                });
            }
        }.inMenu());

        add(new Screen("roll-allocation", "students", "A", "label", "Roll Allocation") {
            @Override public String title() { return word("Roll Allocation", "Enrollment Allocation"); }
            @Override public void build(final Page p, String arg) {
                p.note("Edit the number and save. Duplicate numbers in the same group are not allowed.");
                final List<Student> list = Session.roster();
                Form f = new Form(p);
                for (Student x : list) f.number(x.id, x.name + " (" + x.group + ")", true, String.valueOf(Integer.parseInt(x.roll)));
                f.submit("Save allocation", new Form.Submit() {
                    @Override public void ok(Form f) {
                        List<String> seen = new ArrayList<>();
                        for (Student x : list) {
                            String key = x.group + ":" + f.num(x.id);
                            if (seen.contains(key)) { f.error(x.id, "Duplicate number"); return; }
                            seen.add(key);
                        }
                        for (Student x : list) x.roll = (f.num(x.id) < 10 ? "0" : "") + f.num(x.id);
                        p.act.toast("Numbers allocated");
                    }
                });
            }
        }.inMenu());

        add(new Screen("promotion", "students", "AH", "rocket", "Promotion") {
            @Override public String title() { return word("Promotion", "Semester Allocation"); }
            @Override public void build(final Page p, String arg) {
                p.banner(title(), "Select current and next academic group", "rocket", "blue");
                Form f = new Form(p);
                groupFields(f, "", "Current ");
                groupFields(f, "next_", "Next ");
                f.date("date", "Effective date", true, "").submit("Review & promote", new Form.Submit() {
                    @Override public void ok(Form f) {
                        p.act.confirm("Confirm promotion", "Students of the selected group will move on " + date(f.get("date")) + ". This is recorded in history.", "Promote",
                                new Runnable() { @Override public void run() { p.act.back(); p.act.toast("Promotion saved"); } });
                    }
                });
            }
        }.inMenu());

        add(new Screen("transfer", "students", "A", "outbox", "Transfer") {
            @Override public String title() { return word("Transfer / TC", "Transfer / Withdrawal"); }
            @Override public void build(final Page p, String arg) {
                p.banner("Transfer / Leaving", "This action changes the student status", "outbox", "orange");
                new Form(p).select("who", "Student", array(names()), null).select("type", "Type", s("Transfer Certificate", "Withdrawal", "Migration"), null)
                        .date("date", "Date", true, Db.TODAY).area("reason", "Reason", true, "").submit("Submit transfer", new Form.Submit() {
                    @Override public void ok(Form f) {
                        final String who = f.get("who");
                        p.act.confirm("Confirm " + f.get("type").toLowerCase(), who + " will be marked as transferred.", "Confirm", new Runnable() {
                            @Override public void run() {
                                byName(who).status = "Disabled";
                                Db.certs.add(new Request(uid("t"), who, "Leaving Certificate", "", "Pending"));
                                p.act.back(); p.act.toast("Transfer recorded");
                            }
                        });
                    }
                });
            }
        }.inMenu());

        add(new Screen("documents", "students", "ASP", "folder", "Documents") {
            @Override public String title() { return is("A") ? "Document Verification" : "My Documents"; }
            @Override public void build(final Page p, String arg) {
                List<Row> rows = new ArrayList<>();
                for (Request doc : is("A") ? Db.docs : Session.mine(Db.docs)) rows.add(new Row("folder", doc.type, doc.who).tag(doc.status).go("document", doc.id));
                p.rows(rows, "No documents yet");
                p.section("Upload document");
                Form f = new Form(p);
                if (is("A")) f.select("who", "Student", array(names()), null);
                f.select("type", "Document type", s("Birth Certificate", "Aadhaar Card", "Previous Marksheet", "Photo", "Leaving Certificate"), null)
                        .file("file", "File", true).submit("Upload", new Form.Submit() {
                    @Override public void ok(Form f) {
                        String who = f.get("who").isEmpty() ? Session.me().name : f.get("who");
                        Db.docs.add(new Request(uid("d"), who, f.get("type"), f.get("file"), "Pending"));
                        p.act.refresh(); p.act.toast("Uploaded for verification");
                    }
                });
            }
        }.inMenu());
        add(new Screen("document", "students", "ASP", "page", "Document") {
            @Override public void build(Page p, String id) {
                Request doc = find(is("A") ? Db.docs : Session.mine(Db.docs), id);
                if (doc == null) { p.empty("Document not found"); return; }
                p.banner(doc.type, doc.who, "folder", "blue", doc.status);
                p.lightButton("Download", say(p, "Demo: downloading " + doc.type));
                if (is("A") && doc.status.equals("Pending")) approve(p, doc, "Verified");
            }
        });

        add(new Screen("bulk-import", "students", "A", "inbox", "Bulk Import") {
            @Override public void build(final Page p, String file) {
                p.banner("Bulk import", "Upload a file to preview before saving", "inbox", "blue");
                if (file == null) {
                    new Form(p).file("file", "CSV / Excel file", true).submit("Preview", new Form.Submit() {
                        @Override public void ok(Form f) { p.act.go("bulk-import", f.get("file")); }
                    });
                    return;
                }
                p.note("Import preview: " + file + " (demo rows)", "blue");
                p.row(new Row("girl", "Meera Joshi", "Row 2 · ADM2026-101").tag("Good"));
                p.row(new Row("boy", "Yash Pawar", "Row 3 · ADM2026-102").tag("Good"));
                p.row(new Row("warning", "Aarav Sharma", "Row 4 · Duplicate admission number").tag("Rejected"));
                p.pair(p.buttonView("Cancel", "light", new Runnable() { @Override public void run() { p.act.back(); } }),
                        p.buttonView("Import 2 valid rows", "", new Runnable() { @Override public void run() { p.act.replace("import-result", null); } }));
            }
        }.inMenu());
        add(new Screen("import-result", "students", "A", "check", "Import Result") {
            @Override public void build(Page p, String arg) {
                p.bigState("check", "Import finished", "2 students imported · 1 row rejected (duplicate)\nDemo result: records are not added.");
                p.button("Go to Student List", "student-list");
            }
        });

        add(new Screen("student-reports", "students", "AH", "chart", "Admission & Strength") {
            @Override public void build(Page p, String arg) {
                p.stats(list(s("plus", "128", "New admissions", "green"), s("outbox", "14", "Transfers", "orange")));
                p.section("Strength by " + word("class", "course"));
                p.bars(school() ? new String[][]{{"Class 1", "92", "184"}, {"Class 2", "80", "160"}, {"Class 5", "100", "201"}, {"Class 10", "74", "149"}}
                        : new String[][]{{"B.Sc. CS", "100", "420"}, {"B.Com", "88", "370"}, {"B.A.", "65", "272"}});
                export(p);
            }
        }.inMenu());

        add(new Screen("my-classes", "students", "T", "school", "My Classes") {
            @Override public String title() { return word("My Classes", "My Subjects"); }
            @Override public void build(Page p, String arg) {
                p.banner(title(), "Only your assigned groups", "school", "blue");
                String[][] c = school() ? new String[][]{{"5-A · Mathematics", "Class teacher · 5 students"}, {"6-A · Mathematics", "Subject teacher"}, {"2-B · Mathematics", "Subject teacher"}}
                        : new String[][]{{"Data Structures", "B.Sc. CS Sem III · Lecture"}, {"DS Lab", "B.Sc. CS Sem III · Practical"}, {"DBMS", "B.Sc. CS Sem III · Lecture"}};
                for (String[] x : c) p.row(new Row("books", x[0], x[1]).tag("Mark", "blue").go("mark"));
                p.section("Roster");
                for (Student x : Session.roster()) p.row(studentRow(x));
            }
        });
        add(new Screen("department", "students", "H", "college", "Department Overview") {
            @Override public void build(Page p, String arg) {
                p.banner("Computer Science", "Department overview", "college", "purple");
                p.stats(list(s("student", "420", "Students", "blue", "student-list"), s("man-teacher", "14", "Faculty", "purple", "workload"),
                        s("trend", average() + "%", "Attendance", "green", "attendance-reports"), s("warning", "" + low().size(), "Low attendance", "red", "low")));
                p.section("Course / Semester");
                for (String t : s("B.Sc. CS · Sem I", "B.Sc. CS · Sem III", "B.Sc. CS · Sem V"))
                    p.row(new Row("books", t, "Attendance, exam and timetable reports").tag("Open", "blue").go("department-reports"));
            }
        });
        add(new Screen("department-reports", "students", "H", "chart", "Department Reports") {
            @Override public void build(Page p, String arg) {
                p.banner("Department Reports", "Attendance, exams and timetable", "chart", "purple");
                for (String[] x : new String[][]{{"attendance-reports", "calendar", "Attendance report"}, {"low", "warning", "Low attendance"}, {"exam-reports", "memo", "Exam performance"},
                        {"approvals", "check", "Pending marks & approvals"}, {"workload", "clock", "Faculty workload"}, {"published-tt", "date", "Department timetable"}})
                    p.row(new Row(x[1], x[2], "Department scope").tag("Open", "blue").go(x[0]));
            }
        });
    }
}
