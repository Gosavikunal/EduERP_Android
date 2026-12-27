package com.eduerp.app.data;

import com.eduerp.app.data.Models.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** In-memory sample data (same as the HTML prototype). Replace these lists with API results. */
public final class Db {
    private Db() {}
    public static final String TODAY = "2026-12-26";

    public static final List<Student> school = new ArrayList<>(), college = new ArrayList<>();
    public static final List<Notice> notices = new ArrayList<>();
    public static final List<Task> tasks = new ArrayList<>();
    public static final List<Request> leaves = new ArrayList<>(), corrections = new ArrayList<>(), concessions = new ArrayList<>(),
            marks = new ArrayList<>(), revals = new ArrayList<>(), docs = new ArrayList<>(), certs = new ArrayList<>(),
            subs = new ArrayList<>(), editRequests = new ArrayList<>();
    public static final List<Payment> payments = new ArrayList<>();
    public static final List<User> users = new ArrayList<>();
    public static final List<Chat> chats = new ArrayList<>();
    public static final List<String[]> heads = new ArrayList<>(), materials = new ArrayList<>(), schoolSetup = new ArrayList<>(), collegeSetup = new ArrayList<>();
    public static final List<int[]> gradeBands = new ArrayList<>();
    public static final List<String> gradeNames = new ArrayList<>();
    public static boolean published = true;

    public static final String[][] HOLIDAYS = {{"25 Dec 2026","Christmas"},{"01 Jan 2027","New Year"},{"14 Jan 2027","Makar Sankranti"},{"26 Jan 2027","Republic Day"}};
    public static final String[][] EXAMS = {{"04 Jan 2027","Mathematics","10:00 AM · A-101","100"},{"05 Jan 2027","English","10:00 AM · A-101","100"},{"07 Jan 2027","Science","10:00 AM · Lab 1","80"}};
    public static final String[][] RESULTS = {{"Mathematics","86","4"},{"English","78","3"},{"Science","91","4"},{"History","69","3"},{"Computer","88","2"}};
    public static final String[] PERIODS = {"09:00","10:00","11:15","12:15"};
    public static final String[] DAYS = {"Mon","Tue","Wed","Thu","Fri","Sat"};

    static {
        school.addAll(Arrays.asList(
            new Student("s1","Aarav Sharma","5-A","01","ADM2026-001","boy",96,"Sunita Sharma",7500),
            new Student("s2","Riya Patil","5-A","02","ADM2026-002","girl",92,"Mahesh Patil",15000),
            new Student("s3","Vedant Kulkarni","5-A","03","ADM2026-003","boy",68,"Anil Kulkarni",5000),
            new Student("s4","Sanvi Jadhav","5-A","04","ADM2026-004","girl",98,"Pooja Jadhav",12000),
            new Student("s5","Om More","5-A","05","ADM2026-005","boy",88,"Sachin More",0),
            new Student("s6","Anaya Sharma","2-B","11","ADM2026-031","girl",91,"Sunita Sharma",15000),
            new Student("s7","Kabir Shaikh","6-A","07","ADM2026-044","boy",72,"Imran Shaikh",7500)));
        college.addAll(Arrays.asList(
            new Student("c1","Aarav Sharma","B.Sc. CS · Sem III","01","EN2025-101","boy",86,"Sunita Sharma",7500),
            new Student("c2","Riya Patil","B.Sc. CS · Sem III","02","EN2025-102","girl",94,"Mahesh Patil",15000),
            new Student("c3","Vedant Kulkarni","B.Sc. CS · Sem III","03","EN2025-103","boy",64,"Anil Kulkarni",5000),
            new Student("c4","Sanvi Jadhav","B.Sc. CS · Sem III","04","EN2025-104","girl",91,"Pooja Jadhav",12000),
            new Student("c5","Om More","B.Sc. CS · Sem III","05","EN2025-105","boy",71,"Sachin More",0),
            new Student("c6","Isha Nair","B.Com · Sem I","09","EN2026-210","girl",89,"Ravi Nair",15000)));
        notices.add(new Notice("n1","Annual Sports Day","Sports Day is on 15 January 2027 on the main ground. Report by 8:00 AM in sports uniform.","24 Dec 2026","Everyone","trophy"));
        notices.add(new Notice("n2","Fee Payment Reminder","Second instalment is due on 10 January 2027.","22 Dec 2026","Students & Parents","card"));
        notices.add(new Notice("n3","Staff Meeting","Academic review meeting on 29 December at 3:30 PM.","21 Dec 2026","Staff","handshake"));
        tasks.add(new Task("h1","Fractions worksheet","Mathematics","29 Dec 2026","Solve questions 1 to 12 from the attached sheet.","fractions.pdf","Published"));
        tasks.add(new Task("h2","My favourite season","English","02 Jan 2027","Write 150 words in your notebook and upload a photo.","guidelines.pdf","Published").submitted("I like winter because...","25 Dec 2026","Submitted",""));
        tasks.add(new Task("h3","Plant cell diagram","Science","18 Dec 2026","Draw and label a plant cell.","cell.pdf","Closed").submitted("Diagram uploaded","17 Dec 2026","Reviewed","Neat work. Label the vacuole. 8/10"));
        tasks.add(new Task("h4","Chapter 6 revision","History","08 Jan 2027","Read chapter 6.","","Draft"));
        leaves.add(new Request("l1","Riya Patil","Leave","","Pending").range("2026-12-28","2026-12-29").reason("Family function"));
        leaves.add(new Request("l2","Aarav Sharma","Leave","","Approved").range("2026-12-10","2026-12-10").reason("Fever"));
        corrections.add(new Request("k1","Vedant Kulkarni","Attendance","","Pending").range("Absent","Present").on("2026-12-22").reason("Was at a school competition"));
        concessions.add(new Request("q1","Om More","Scholarship","25%","Pending").reason("Merit"));
        marks.add(new Request("m1","","Mathematics","Term 1","Pending approval"));
        marks.add(new Request("m2","","Science","Term 1","Approved"));
        marks.add(new Request("m3","","English","Term 1","Not entered"));
        revals.add(new Request("v1","Aarav Sharma","Mathematics","","Pending").reason("Total appears incorrect"));
        docs.add(new Request("d1","Aarav Sharma","Birth Certificate","","Verified"));
        docs.add(new Request("d2","Aarav Sharma","Aadhaar Card","","Pending"));
        docs.add(new Request("d3","Riya Patil","Previous Marksheet","","Pending"));
        certs.add(new Request("t1","Sanvi Jadhav","Bonafide Certificate","","Pending"));
        certs.add(new Request("t2","Riya Patil","Leaving Certificate","","Approved"));
        subs.add(new Request("u1","","Mathematics · 10:00","Mr. Deshmukh → Ms. Patil · 28 Dec","Pending"));
        payments.add(new Payment("RCP-1001","s1",7500,"UPI","UPI882134","2026-06-12"));
        payments.add(new Payment("RCP-1002","s2",15000,"Card","CRD10022","2026-06-14"));
        payments.add(new Payment("RCP-1003","c1",7500,"Online","NET55120","2026-07-02"));
        users.add(new User("a1","Amit Deshmukh","Teacher","5-A · Mathematics",true));
        users.add(new User("a2","Riya Patil","Student","5-A",true));
        users.add(new User("a3","Sunita Sharma","Parent","Aarav, Anaya",true));
        users.add(new User("a4","Old Account","Teacher","—",false));
        chats.add(new Chat("g1","Parent: Sunita Sharma","ATP").msg("P","Aarav will be 15 minutes late on Monday.","09:10").msg("T","Noted, thank you for informing.","09:24"));
        chats.add(new Chat("g2","Class help desk","ASH").msg("S","When will the exam schedule be shared?","Yesterday").msg("A","It is now available under Exams.","Yesterday"));
        heads.add(new String[]{"Tuition Fee","10000"}); heads.add(new String[]{"Development / Lab Fee","3000"});
        heads.add(new String[]{"Activity Fee","1000"}); heads.add(new String[]{"Exam Fee","1000"});
        materials.add(new String[]{"Fractions notes","Mathematics · PDF · 1.2 MB"});
        materials.add(new String[]{"Grammar handbook","English · PDF · 2.4 MB"});
        materials.add(new String[]{"Cell structure video","Science · Video · 14 MB"});
        schoolSetup.add(new String[]{"Class 5 · A","40 seats"}); schoolSetup.add(new String[]{"Class 5 · B","40 seats"}); schoolSetup.add(new String[]{"Class 2 · B","35 seats"});
        collegeSetup.add(new String[]{"Computer Science · B.Sc. CS","6 semesters"}); collegeSetup.add(new String[]{"Commerce · B.Com","6 semesters"});
        grade("A+",90,100,10); grade("A",80,89,9); grade("B+",70,79,8); grade("B",60,69,7); grade("C",40,59,6); grade("F",0,39,0);
    }
    private static void grade(String n, int min, int max, int point) { gradeNames.add(n); gradeBands.add(new int[]{min, max, point}); }

    public static <T> List<T> list(List<T> l) { return new ArrayList<>(l); }
}
