package com.eduerp.app.data;

/** Plain model classes. Map your API responses to these. */
public final class Models {
    private Models() {}

    public static class Student {
        public String id, name, group, roll, adm, icon, guardian, phone, dob, gender, status = "Active";
        public int att, total = 15000, paid;
        public Student(String id, String name, String group, String roll, String adm, String icon, int att, String guardian, int paid) {
            this.id = id; this.name = name; this.group = group; this.roll = roll; this.adm = adm;
            this.icon = icon; this.att = att; this.guardian = guardian; this.paid = paid;
            this.phone = "98220 1" + (1000 + Integer.parseInt(roll) * 37);
            this.dob = "2015-03-1" + (Integer.parseInt(roll) % 9);
            this.gender = icon.equals("girl") ? "Female" : "Male";
        }
        public int due() { return total - paid; }
    }

    public static class Notice {
        public String id, title, body, date, audience, icon;
        public boolean read;
        public Notice(String id, String title, String body, String date, String audience, String icon) {
            this.id = id; this.title = title; this.body = body; this.date = date; this.audience = audience; this.icon = icon;
        }
    }

    public static class Task {
        public String id, title, subject, due, body, file, state;
        public String subText, subAt, subStatus, feedback = "";
        public Task(String id, String title, String subject, String due, String body, String file, String state) {
            this.id = id; this.title = title; this.subject = subject; this.due = due; this.body = body; this.file = file; this.state = state;
        }
        public Task submitted(String text, String at, String status, String fb) {
            subText = text; subAt = at; subStatus = status; feedback = fb; return this;
        }
    }

    /** Anything that has a person and a status: leave, correction, concession, revaluation, certificate, document... */
    public static class Request {
        public String id, who, type, detail, reason, from, to, date, status;
        public Request(String id, String who, String type, String detail, String status) {
            this.id = id; this.who = who; this.type = type; this.detail = detail; this.status = status;
        }
        public Request reason(String r) { reason = r; return this; }
        public Request range(String f, String t) { from = f; to = t; return this; }
        public Request on(String d) { date = d; return this; }
    }

    public static class Payment {
        public String id, studentId, mode, ref, date;
        public int amount;
        public boolean refunded;
        public Payment(String id, String studentId, int amount, String mode, String ref, String date) {
            this.id = id; this.studentId = studentId; this.amount = amount; this.mode = mode; this.ref = ref; this.date = date;
        }
    }

    public static class User {
        public String id, name, role, scope;
        public boolean active;
        public User(String id, String name, String role, String scope, boolean active) {
            this.id = id; this.name = name; this.role = role; this.scope = scope; this.active = active;
        }
    }

    public static class Chat {
        public String id, with, roles;
        public java.util.List<String[]> messages = new java.util.ArrayList<>(); // {roleCode, text, time}
        public Chat(String id, String with, String roles) { this.id = id; this.with = with; this.roles = roles; }
        public Chat msg(String role, String text, String at) { messages.add(new String[]{role, text, at}); return this; }
    }
}
