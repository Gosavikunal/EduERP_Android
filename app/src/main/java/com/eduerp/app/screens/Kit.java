package com.eduerp.app.screens;

import com.eduerp.app.data.Models.*;
import com.eduerp.app.data.Session;
import com.eduerp.app.ui.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/** Helpers shared by the screen files. */
final class Kit {
    private Kit() {}
    static boolean is(String roles) { return Session.is(roles); }
    static boolean school() { return Session.isSchool(); }
    static String word(String a, String b) { return Session.word(a, b); }
    static String hw() { return word("Homework", "Assignment"); }
    static String inr(int n) { return Ui.inr(n); }
    static String date(String iso) { return Ui.date(iso); }
    static String uid(String p) { return p + UUID.randomUUID().toString().substring(0, 6); }
    static boolean can(String id) { Screen s = Registry.get(id); return s != null && s.allowed(); }
    static List<String> names() { return names(Session.roster()); }
    static List<String> names(List<Student> l) { List<String> o = new ArrayList<>(); for (Student s : l) o.add(s.name); return o; }
    static String[] array(List<String> l) { return l.toArray(new String[0]); }
    static List<String> of(String... a) { return new ArrayList<>(Arrays.asList(a)); }
    static List<String[]> list(String[]... a) { return new ArrayList<>(Arrays.asList(a)); }
    static String[] s(String... a) { return a; }
    static Student byName(String name) {
        for (Student s : Session.allStudents()) if (s.name.equals(name)) return s;
        return Session.allStudents().get(0);
    }
    static Request find(List<Request> l, String id) { for (Request r : l) if (r.id.equals(id)) return r; return null; }
    static Row studentRow(Student s) {
        return new Row(s.icon, s.name, s.group + " · Roll " + s.roll + " · " + s.adm).tag(s.status).tone("green").go("student-profile", s.id);
    }
    static int average() {
        int sum = 0; List<Student> l = Session.roster();
        for (Student s : l) sum += s.att;
        return l.isEmpty() ? 0 : Math.round(sum / (float) l.size());
    }
    static List<Student> low() {
        List<Student> o = new ArrayList<>();
        for (Student s : Session.roster()) if (s.att < Session.threshold) o.add(s);
        return o;
    }

    /** Class/Division for school, Department/Course/Semester for college. */
    static void groupFields(Form f, String prefix, String label) {
        if (school()) {
            f.select(prefix + "class", label + "Class", s("5", "1", "2", "6", "10"), "5");
            f.select(prefix + "div", label + "Division", s("A", "B", "C"), "A");
        } else {
            f.select(prefix + "dept", label + "Department", s("Computer Science", "Commerce", "Arts"), "Computer Science");
            f.select(prefix + "course", label + "Course", s("B.Sc. CS", "B.Com", "B.A."), "B.Sc. CS");
            f.select(prefix + "sem", label + "Year / Semester", s("Sem III", "Sem I", "Sem IV", "Sem V"), "Sem III");
        }
    }
    static String group(Form f) { return school() ? f.get("class") + "-" + f.get("div") : f.get("course") + " · " + f.get("sem"); }

    static void childPicker(final Page p) {
        List<Student> kids = new ArrayList<>();
        for (Student s : Session.allStudents()) if (s.guardian.equals("Sunita Sharma")) kids.add(s);
        List<String> labels = new ArrayList<>();
        for (Student s : kids) labels.add(s.name + " · " + s.group);
        if (!Session.ui.containsKey("kid")) Session.ui.put("kid", Session.me().name + " · " + Session.me().group);
        String picked = Session.ui.get("kid");
        for (int i = 0; i < kids.size(); i++) if (labels.get(i).equals(picked)) Session.child = kids.get(i).id;
        p.tabs("kid", labels);
    }

    static void decide(final Page p, final Request r, final String status) {
        if (!is("ATH")) { p.act.toast("Not permitted"); return; }
        p.act.confirm(status.equals("Rejected") ? "Reject this request?" : "Approve this request?",
                "The decision is recorded with your name and time.", status.equals("Rejected") ? "Reject" : "Approve", new Runnable() {
            @Override public void run() { r.status = status; p.act.refresh(); p.act.toast(status); }
        });
    }
    static void approve(final Page p, final Request r) { approve(p, r, "Approved"); }
    static void approve(final Page p, final Request r, final String yes) {
        p.pair(p.buttonView("Approve", "ok", new Runnable() { @Override public void run() { decide(p, r, yes); } }),
               p.buttonView("Reject", "danger", new Runnable() { @Override public void run() { decide(p, r, "Rejected"); } }));
    }
    static Runnable say(final Page p, final String text) {
        return new Runnable() { @Override public void run() { p.act.toast(text); } };
    }
    static void export(Page p) { p.lightButton("Export PDF / Excel", say(p, "Demo: PDF / Excel export requested")); }
}
