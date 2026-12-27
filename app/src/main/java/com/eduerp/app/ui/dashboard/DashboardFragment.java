package com.eduerp.app.ui.dashboard;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.view.View;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ImageView;
import android.animation.ObjectAnimator;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.eduerp.app.MainActivity;
import com.eduerp.app.data.Session;
import com.eduerp.app.data.Models.Notice;
import com.eduerp.app.data.Models.Request;
import com.eduerp.app.data.Models.Student;
import com.eduerp.app.data.Models.Task;
import com.eduerp.app.data.repository.DashboardRepository;
import com.eduerp.app.R;
import com.eduerp.app.ui.Page;
import com.eduerp.app.ui.Row;
import com.eduerp.app.ui.Ui;
import java.util.ArrayList;
import java.util.List;

public class DashboardFragment extends Fragment {

    private LinearLayout root;
    private DashboardViewModel viewModel;
    private DashboardRepository repo;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        root = new LinearLayout(requireContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutParams(new ViewGroup.LayoutParams(-1, -2));
        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(DashboardViewModel.class);
        repo = viewModel.getRepository();
        buildDashboard();
    }

    private void buildDashboard() {
        root.removeAllViews();
        // Since Page takes a MainActivity, and we are in MainHostActivity,
        // Page expects com.eduerp.app.MainActivity.
        // The prompt says "Reuse those layouts...". I will recreate the layout building locally or with the Page if we can.
        // But Page explicitly requires `com.eduerp.app.MainActivity`.
        // To not break the rule of not changing UI classes yet, I will write the equivalent using inflaters manually
        // because I am not allowed to modify `Page.java` in this step.
        // Wait, the prompt says "Reuse those layouts (inflate or include...)" so I can just inflate them manually.
        
        List<Student> all = repo.getAllStudents();
        Student me = repo.getMe();
        int collected = 0, dues = 0, open = 0, review = 0, approvals = 0;
        for (Student x : all) { collected += x.paid; dues += x.due(); }
        for (Task t : repo.getTasks()) {
            if ("Submitted".equals(t.subStatus)) review++;
            if (t.state.equals("Published") && t.subStatus == null) open++;
        }
        for (Request r : repo.getCorrections()) if (r.status.equals("Pending")) approvals++;
        for (Request r : repo.getConcessions()) if (r.status.equals("Pending")) approvals++;
        for (Request r : repo.getMarks()) if (r.status.equals("Pending approval")) approvals++;

        hero("Hello, " + Session.personName() + " 👋", Session.role + " · " + Session.instName(), Session.roleIcon(Session.role),
                "Academic Year  " + Session.year + "  ▾", () -> {
            final String[] years = {"2025-2026", "2026-2027", "2027-2028"};
            new AlertDialog.Builder(requireContext()).setTitle("Academic Year").setItems(years, (d, which) -> {
                viewModel.setAcademicYear(years[which]);
                ((MainHostActivity) requireActivity()).setupHeader();
                ((MainHostActivity) requireActivity()).setupDrawer();
                buildDashboard(); // refresh
            }).show();
        });

        if (Session.role.equals("Parent")) {
            section("Linked child");
            // childPicker logic
            childPicker();
            me = repo.getMe(); // in case it changed
        }

        List<String[]> kpi = null, quick = null;
        List<Row> today = new ArrayList<>();

        switch (Session.inst + ":" + Session.role) {
            case "school:Admin":
                kpi = list(k("student", "1,240", "Students", "blue", "student-list"), k("woman-teacher", "48", "Teachers", "purple", "users"),
                        k("school", "32", "Classes", "orange", "academic-setup"), k("trend", "96%", "Today attendance", "green", "attendance-reports"),
                        k("money", Ui.inr(collected), "Fees collected", "purple", "fees"), k("hourglass", Ui.inr(dues), "Fee dues", "orange", "pending-fees"));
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
                        k("card", Ui.inr(me.due()), "Fee status", "purple", "fee-detail"), k("trophy", repo.isResultPublished() ? "82%" : "—", "Last result", "orange", "report-card"));
                quick = list(s("task-list", "books", "View Homework"), s("task-list", "outbox", "Submit Work"), s("att-detail", "calendar", "Attendance"), s("report-card", "trophy", "Result"));
                today.add(today("clock", "Next class: Mathematics", "09:00 · A-101", "tt-class"));
                today.add(today("date", "Next exam: Mathematics", "04 Jan 2027", "exam-schedule"));
                break;
            case "school:Parent":
                List<Request> leave = mine(repo.getLeaves());
                kpi = list(k("trend", me.att + "%", "Attendance", "green", "att-detail"), k("card", Ui.inr(me.due()), "Fee due", "purple", "fee-detail"),
                        k("books", "" + open, "Homework due", "pink", "task-list"), k("door", leave.isEmpty() ? "None" : leave.get(0).status, "Leave status", "orange", "leaves"));
                quick = list(s("fee-detail", "card", "Pay Fees"), s("att-detail", "calendar", "View Attendance"), s("messages", "envelope", "Contact School"), s("pay-history", "receipt", "Receipts"));
                today.add(today("date", "Exam schedule", "Mathematics on 04 Jan", "exam-schedule"));
                today.add(today("trophy", "Published results", "Term 1 report card", "report-card"));
                break;
            case "college:Admin":
                kpi = list(k("student", "3,560", "Students", "blue", "student-list"), k("man-teacher", "120", "Faculty", "purple", "users"),
                        k("college", "12", "Departments", "orange", "academic-setup"), k("books", "42", "Courses", "pink", "academic-setup"),
                        k("trend", "88%", "Sem attendance", "green", "attendance-reports"), k("money", Ui.inr(collected), "Fees collected", "purple", "fees"));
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
                        k("trophy", "8.6", "CGPA", "orange", "sgpa"), k("card", Ui.inr(me.due()), "Fee due", "purple", "fee-detail"));
                quick = list(s("att-detail", "calendar", "View Attendance"), s("task-list", "outbox", "Submit Assignment"), s("sgpa", "trophy", "Result"));
                today.add(today("warning", "Low attendance: Mathematics 68%", "Minimum required " + Session.threshold + "%", "att-detail"));
                today.add(today("date", "Semester exam 04 Jan", "Exam schedule", "exam-schedule"));
                break;
            default:
                kpi = list(k("student", "420", "Dept. students", "blue", "department"), k("man-teacher", "14", "Dept. faculty", "purple", "department"),
                        k("trend", "87%", "Sem attendance", "green", "attendance-reports"), k("warning", "" + repo.getLowAttendance().size(), "Low attendance", "red", "low"),
                        k("memo", "62%", "Exam completion", "orange", "exam-reports"), k("clock", "" + approvals, "Approvals", "pink", "approvals"));
                quick = list(s("attendance-reports", "chart", "Review Attendance"), s("department-reports", "clipboard", "Department Reports"), s("approvals", "check", "Approvals"));
                today.add(today("warning", "1 timetable conflict", "Lab 1 · Monday", "conflicts"));
                today.add(today("man-teacher", "Faculty workload", "Average 16 hrs / week", "workload"));
        }
        
        stats(kpi);
        section("Quick Actions");
        quick(quick);
        section("Today & Upcoming");
        rows(today);
        
        section("Recent Notices", "See all", () -> viewModel.showToast("Coming soon"));
        List<Notice> n = repo.getNotices();
        for (int i = 0; i < Math.min(2, n.size()); i++) {
            Notice no = n.get(i);
            row(new Row(no.icon, no.title, no.date + " · " + no.audience).tag(no.read ? "Read" : "New").go("notice", no.id));
        }
    }

    private void childPicker() {
        List<Student> children = new ArrayList<>();
        for(Student s : repo.getAllStudents()) {
           if(s.guardian != null && s.guardian.equals(Session.personName())) children.add(s);
        }
        if (children.isEmpty()) return;
        
        android.widget.HorizontalScrollView h = new android.widget.HorizontalScrollView(requireContext());
        h.setHorizontalScrollBarEnabled(false); 
        h.setClipToPadding(false);
        LinearLayout l = Ui.box(requireContext(), true);
        l.setPadding(Ui.dp(requireContext(), 2), Ui.dp(requireContext(), 3), Ui.dp(requireContext(), 2), Ui.dp(requireContext(), 5));
        h.addView(l);
        add(h, 10);
        
        for (Student c : children) {
            android.widget.TextView p = Ui.text(requireContext(), c.name, 11, Ui.MUTED, "bold");
            p.setPadding(Ui.dp(requireContext(), 14), Ui.dp(requireContext(), 10), Ui.dp(requireContext(), 14), Ui.dp(requireContext(), 10));
            LinearLayout.LayoutParams lp = Ui.lp(-2, -2); lp.rightMargin = Ui.dp(requireContext(), 8); p.setLayoutParams(lp);
            boolean on = c.id.equals(Session.child);
            p.setTextColor(on ? Ui.WHITE : Ui.MUTED);
            p.setBackground(Ui.round(on ? Ui.BRAND : Ui.WHITE, Ui.dp(requireContext(), 30)));
            p.setElevation(Ui.dp(requireContext(), 2));
            
            p.setOnClickListener(v -> {
                Session.child = c.id;
                buildDashboard();
            });
            l.addView(p);
        }
    }

    private List<Request> mine(List<Request> all) {
        return Session.mine(all);
    }

    private String[] k(String icon, String value, String label, String tone, String link) {
        return new String[]{icon, value, label, tone, link};
    }

    private String[] s(String link, String icon, String label) {
        return new String[]{link, icon, label};
    }

    private Row today(String icon, String title, String sub, String screen) {
        return new Row(icon, title, sub).tag("Open", "blue").go(screen);
    }
    
    @SafeVarargs
    private final <T> List<T> list(T... items) {
        List<T> l = new ArrayList<>();
        java.util.Collections.addAll(l, items);
        return l;
    }

    private void add(View v, int topMarginDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = Ui.dp(requireContext(), topMarginDp);
        root.addView(v, lp);
    }

    // Implementing Page layout builders manually using getLayoutInflater()
    public void hero(String title, String sub, String icon, String yearLabel, Runnable onYear) {
        View v = getLayoutInflater().inflate(R.layout.view_hero, root, false);
        Ui.applyFont(v);
        ((TextView) v.findViewById(R.id.title)).setText(title);
        ((TextView) v.findViewById(R.id.sub)).setText(sub);
        ImageView i = v.findViewById(R.id.icon);
        Ui.icon(i, icon); 
        floating(i, 0);
        TextView y = v.findViewById(R.id.year);
        y.setText(yearLabel); 
        y.setOnClickListener(x -> onYear.run());
        add(v, 0);
    }

    private void floating(View v, int delay) {
        final android.animation.ObjectAnimator a = android.animation.ObjectAnimator.ofFloat(v, "translationY", 0, -Ui.dp(requireContext(), 7), 0);
        a.setDuration(4000); a.setStartDelay(delay); a.setRepeatCount(android.animation.ObjectAnimator.INFINITE);
        v.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View x) { a.start(); }
            @Override public void onViewDetachedFromWindow(View x) { a.cancel(); }
        });
    }

    public void section(String title) { section(title, null, null); }
    public void section(String title, String action, Runnable r) {
        LinearLayout l = Ui.box(requireContext(), true);
        l.addView(Ui.text(requireContext(), title, 16, Ui.INK, "extrabold"), Ui.weight());
        if (action != null) {
            android.widget.TextView a = Ui.text(requireContext(), action, 12, Ui.BRAND, "extrabold");
            a.setPadding(Ui.dp(requireContext(), 8), Ui.dp(requireContext(), 4), 0, Ui.dp(requireContext(), 4)); 
            a.setOnClickListener(x -> r.run()); 
            l.addView(a);
        }
        add(l, 24);
        root.addView(new View(requireContext()), new LinearLayout.LayoutParams(-1, Ui.dp(requireContext(), 12)));
    }

    public void stats(List<String[]> items) {
        for (int i = 0; i < items.size(); i += 2) {
            LinearLayout row = Ui.box(requireContext(), true);
            row.setBaselineAligned(false);
            add(row, i == 0 ? 14 : 12);
            for (int j = 0; j < 2; j++) {
                if (i + j >= items.size()) { row.addView(new View(requireContext()), Ui.weight()); continue; }
                String[] s = items.get(i + j);
                View v = getLayoutInflater().inflate(R.layout.view_stat, row, false);
                Ui.applyFont(v);
                Ui.icon(v.findViewById(R.id.icon), s[0]);
                v.findViewById(R.id.pad).setBackground(Ui.round(Ui.tone(s[3])[0], Ui.dp(requireContext(), 16)));
                ((android.widget.TextView) v.findViewById(R.id.value)).setText(s[1]);
                ((android.widget.TextView) v.findViewById(R.id.label)).setText(s[2]);
                v.setOnClickListener(x -> viewModel.showToast("Coming soon"));
                if (j == 1) ((LinearLayout.LayoutParams) v.getLayoutParams()).leftMargin = Ui.dp(requireContext(), 12);
                row.addView(v);
            }
        }
        root.addView(new View(requireContext()), new LinearLayout.LayoutParams(-1, Ui.dp(requireContext(), 14)));
    }

    public void quick(List<String[]> items) {
        String[] tones = {"blue", "green", "purple", "pink", "orange"};
        LinearLayout row = Ui.box(requireContext(), true);
        row.setBaselineAligned(false);
        add(row, 0);
        row.setGravity(Gravity.TOP);
        int i = 0;
        for (String[] s : items) {
            View v = getLayoutInflater().inflate(R.layout.view_quick, row, false);
            Ui.applyFont(v);
            View pad = v.findViewById(R.id.pad);
            pad.setBackground(Ui.gradient(Ui.WHITE, Ui.tone(tones[i++ % 5])[1], Ui.dp(requireContext(), 22)));
            if (items.size() > 4) { pad.getLayoutParams().width = Ui.dp(requireContext(), 56); pad.getLayoutParams().height = Ui.dp(requireContext(), 56); }
            Ui.icon(v.findViewById(R.id.icon), s[1]);
            ((android.widget.TextView) v.findViewById(R.id.title)).setText(s[2]);
            v.setOnClickListener(x -> viewModel.showToast("Coming soon"));
            row.addView(v);
        }
        for (; i < 4; i++) row.addView(new View(requireContext()), Ui.weight());
    }

    public void rows(List<Row> rows) {
        for (Row r : rows) row(r);
    }
    
    public void row(Row r) {
        View v = getLayoutInflater().inflate(R.layout.view_row, root, false);
        Ui.applyFont(v);
        v.findViewById(R.id.pad).setBackground(Ui.round(Ui.tone(r.tone)[0], Ui.dp(requireContext(), 16)));
        Ui.icon(v.findViewById(R.id.icon), r.icon);
        ((android.widget.TextView) v.findViewById(R.id.title)).setText(r.title);
        ((android.widget.TextView) v.findViewById(R.id.sub)).setText(r.sub);
        android.widget.TextView tag = v.findViewById(R.id.tag);
        if (r.tag.isEmpty()) tag.setVisibility(View.GONE);
        else {
            int[] t = Ui.tone(r.tagTone != null ? r.tagTone : Ui.toneOf(r.tag));
            tag.setText(r.tag); tag.setTextColor(t[2]); tag.setBackground(Ui.round(t[0], Ui.dp(requireContext(), 30)));
        }
        v.setOnClickListener(x -> viewModel.showToast("Coming soon"));
        add(v, 10);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        root = null;
    }
}
