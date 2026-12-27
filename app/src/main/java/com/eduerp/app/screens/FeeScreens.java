package com.eduerp.app.screens;

import com.eduerp.app.data.*;
import com.eduerp.app.data.Models.*;
import com.eduerp.app.ui.*;
import java.util.ArrayList;
import java.util.List;
import static com.eduerp.app.screens.Kit.*;
import static com.eduerp.app.screens.Registry.add;

/** Model 4 - Fees. */
final class FeeScreens {
    private FeeScreens() {}

    private static Payment findPayment(String id) {
        for (Payment p : Db.payments) {
            if (!p.id.equals(id)) continue;
            for (Student x : Session.allStudents())
                if (x.id.equals(p.studentId) && (is("A") || p.studentId.equals(Session.meId()))) return p;
        }
        return null;
    }
    private static String nextReceipt() { return "RCP-" + (1001 + Db.payments.size()); }

    private static void takePayment(final Page p, final Student st, final Form f, final String ref) {
        final int amount = f.num("amt");
        final String mode = f.get("mode");
        if (amount <= 0) { f.error("amt", "Amount must be greater than 0"); return; }
        if (amount > st.due()) { f.error("amt", "Balance is only " + inr(st.due())); return; }
        if (!mode.equals("Cash") && ref.isEmpty()) { f.error("ref", "Reference is required for this mode"); return; }
        for (Payment x : Db.payments) if (!ref.isEmpty() && x.ref.equalsIgnoreCase(ref)) { f.error("ref", "Duplicate transaction reference"); return; }
        p.act.confirm("Confirm payment", inr(amount) + " by " + mode + " for " + st.name, "Confirm", new Runnable() {
            @Override public void run() {
                // TODO API: verify the payment on the server before marking it paid
                String id = nextReceipt();
                Db.payments.add(new Payment(id, st.id, amount, mode, ref.isEmpty() ? "CASH-" + id : ref, Db.TODAY));
                st.paid += amount;
                p.act.replace("pay-success", id);
            }
        });
    }

    static void register() {
        add(new Screen("fee-summary", "fees", "H", "chart", "Department Fee Summary") {
            @Override public String roles() { return Session.hodFees ? "H" : ""; }
            @Override public void build(Page p, String arg) {
                p.banner("Department fees", "Aggregate only. Student-wise finance is hidden.", "chart", "purple");
                p.bars(new String[][]{{"Collected", "75", "₹31,50,000"}, {"Pending", "25", "₹10,50,000"}});
            }
        }.inMenu());

        add(new Screen("fee-heads", "fees", "A", "label", "Fee Heads") {
            @Override public void build(final Page p, String arg) {
                for (String[] h : Db.heads) p.row(new Row("coin", h[0], "Default " + inr(Integer.parseInt(h[1]))).tag("Active"));
                p.section("Add fee head");
                new Form(p).text("name", "Head name", true, "").number("amt", "Default amount (₹)", true, "").submit("Add head", new Form.Submit() {
                    @Override public void ok(Form f) {
                        for (String[] h : Db.heads) if (h[0].equalsIgnoreCase(f.get("name"))) { f.error("name", "This fee head already exists"); return; }
                        if (f.num("amt") <= 0) { f.error("amt", "Amount must be greater than 0"); return; }
                        Db.heads.add(new String[]{f.get("name"), "" + f.num("amt")});
                        p.act.refresh(); p.act.toast("Fee head added");
                    }
                });
            }
        }.inMenu());

        add(new Screen("fee-structure", "fees", "A", "clipboard", "Fee Structure") {
            @Override public void build(final Page p, String arg) {
                p.banner("Fee structure", word("Annual / term fees", "Semester / course fees"), "clipboard", "purple");
                Form f = new Form(p);
                f.select("year", "Academic year", s("2026-2027", "2027-2028"), null);
                groupFields(f, "", "");
                f.select("type", "Fee type", school() ? s("Annual", "Term") : s("Semester", "Course"), null);
                for (int i = 0; i < Db.heads.size(); i++) f.number("h" + i, Db.heads.get(i)[0] + " (₹)", false, Db.heads.get(i)[1]);
                f.select("inst", "Instalments", s("2", "1", "3", "4"), null).date("due", "First due date", true, "").submit("Save structure", new Form.Submit() {
                    @Override public void ok(Form f) {
                        int total = 0;
                        for (int i = 0; i < Db.heads.size(); i++) total += f.num("h" + i);
                        if (total <= 0) { p.act.toast("Total must be greater than 0"); return; }
                        p.act.back(); p.act.toast("Structure saved · Total " + inr(total));
                    }
                });
            }
        }.inMenu());

        add(new Screen("assign-group", "fees", "A", "family", "Group Fee Assignment") {
            @Override public void build(final Page p, String arg) {
                p.banner("Group assignment", word("Assign by class / division", "Assign by department / course / semester"), "label", "purple");
                Form f = new Form(p);
                groupFields(f, "", "");
                f.select("structure", "Fee structure", s("Standard 2026-27 · ₹15,000", "With transport · ₹21,000"), null).submit("Assign fees", new Form.Submit() {
                    @Override public void ok(Form f) {
                        p.act.confirm("Assign fees?", "A fee demand will be created for every student in this group.", "Assign",
                                new Runnable() { @Override public void run() { p.act.back(); p.act.toast("Fees assigned to group"); } });
                    }
                });
            }
        }.inMenu());

        add(new Screen("assign-individual", "fees", "A", "idcard", "Individual Assignment") {
            @Override public void build(final Page p, String id) {
                p.banner("Individual assignment", "Add a demand for one student", "label", "purple");
                List<String> heads = new ArrayList<>();
                for (String[] h : Db.heads) heads.add(h[0]);
                new Form(p).select("who", "Student", array(names(Session.allStudents())), id == null ? null : Session.student(id).name)
                        .select("head", "Fee head", array(heads), null).number("amt", "Amount (₹)", true, "").submit("Assign fee", new Form.Submit() {
                    @Override public void ok(Form f) {
                        if (f.num("amt") <= 0) { f.error("amt", "Amount must be greater than 0"); return; }
                        byName(f.get("who")).total += f.num("amt");
                        p.act.back(); p.act.toast("Fee assigned");
                    }
                });
            }
        }.inMenu());

        add(new Screen("fee-detail", "fees", "ASP", "card", "Student Fee Detail") {
            @Override public String title() { return is("P") ? "Child Fee Detail" : is("S") ? "My Fees" : "Student Fee Detail"; }
            @Override public void build(Page p, String id) {
                Student st;
                if (is("P")) childPicker(p);
                if (is("A")) {
                    if (id != null && !Session.ui.containsKey("who")) Session.ui.put("who", Session.student(id).name);
                    st = byName(p.tabs("who", names(Session.allStudents())));
                } else st = Session.me();
                p.stats(list(s("money", inr(st.total), "Total demand", "purple"), s("check", inr(st.paid), "Paid", "green"),
                        s("hourglass", inr(st.due()), "Balance", st.due() > 0 ? "orange" : "green"), s("date", st.due() > 0 ? "10 Jan" : "—", "Next due", "blue")));
                p.section("Instalments");
                for (int n = 1; n <= 2; n++) {
                    int each = st.total / 2;
                    boolean done = st.paid >= each * n;
                    p.row(new Row("coin", "Instalment " + n + " · " + inr(each), n == 1 ? "Due 10 Jun 2026" : "Due 10 Jan 2027").tag(done ? "Paid" : n == 1 ? "Overdue" : "Pending"));
                }
                if (st.due() > 0) p.button(is("A") ? "Collect payment" : "Pay " + inr(st.due()), is("A") ? "collect" : "pay", st.id);
                p.pair(p.buttonView("Payment history", "light", p.nav("pay-history", null)), p.buttonView("Concession", "light", p.nav("concessions", null)));
            }
        }.inMenu());

        add(new Screen("collect", "fees", "A", "money", "Collect Payment") {
            @Override public void build(final Page p, String id) {
                List<Student> owing = new ArrayList<>();
                for (Student x : Session.allStudents()) if (x.due() > 0) owing.add(x);
                if (owing.isEmpty()) { p.empty("No pending dues"); return; }
                Student selected = owing.get(0);
                for (Student x : owing) if (x.id.equals(id)) selected = x;
                p.banner("Collect payment", "Partial payment allowed", "card", "purple");
                new Form(p).select("who", "Student", array(names(owing)), selected.name).number("amt", "Amount (₹) — see balance below", true, "")
                        .select("mode", "Payment mode", s("Cash", "UPI", "Card", "Online", "Bank Transfer"), null).plain("ref", "Transaction reference", false, "")
                        .submit("Collect", new Form.Submit() {
                    @Override public void ok(Form f) { takePayment(p, byName(f.get("who")), f, f.get("ref")); }
                });
                p.section("Balances");
                for (Student x : owing) p.row(new Row(x.icon, x.name, "Balance " + inr(x.due())).tag("Select", "blue").go("collect", x.id));
            }
        }.inMenu());
        add(new Screen("pay", "fees", "SP", "card", "Pay Fees") {
            @Override public void build(final Page p, String arg) {
                final Student st = Session.me();
                if (st.due() <= 0) { p.empty("No pending dues", "check"); return; }
                p.banner("Pay fees", st.name + " · Balance " + inr(st.due()), "card", "purple");
                p.note("Demo only. In production use a payment gateway; never store card or UPI details in the app.");
                new Form(p).number("amt", "Amount (₹)", true, "" + st.due()).select("mode", "Pay with", s("UPI", "Card", "Online"), null).submit("Continue to pay", new Form.Submit() {
                    @Override public void ok(Form f) { takePayment(p, st, f, "PG" + System.currentTimeMillis()); }
                });
            }
        });
        add(new Screen("pay-success", "fees", "ASP", "check", "Payment Confirmation") {
            @Override public void build(Page p, String id) {
                Payment x = findPayment(id);
                if (x == null) { p.empty("Payment not found"); return; }
                p.bigState("check", "Payment successful", inr(x.amount) + " · " + x.mode + "\nReference " + x.ref);
                p.button("View receipt", "receipt", x.id);
                p.lightButton("Payment history", "pay-history");
            }
        });
        add(new Screen("receipt", "fees", "ASP", "receipt", "Receipt") {
            @Override public void build(Page p, String id) {
                Payment x = findPayment(id);
                if (x == null) { p.empty("Receipt not found"); return; }
                Student st = Session.student(x.studentId);
                p.bigState("receipt", inr(x.amount), Session.instName() + "\nFee receipt · " + x.id);
                p.kv("Student", st.name, "Number", st.adm, "Group", st.group, "Date", date(x.date), "Mode", x.mode, "Reference", x.ref, "Balance", inr(st.due()));
                p.button("Download / Print", say(p, "Demo: receipt download requested"));
                if (is("A")) p.lightButton("Refund / Adjustment", p.nav("refund", x.id));
            }
        });
        add(new Screen("pay-history", "fees", "ASP", "receipt", "Payment History") {
            @Override public void build(Page p, String arg) {
                if (is("P")) childPicker(p);
                List<Row> rows = new ArrayList<>();
                for (int i = Db.payments.size() - 1; i >= 0; i--) {
                    Payment x = Db.payments.get(i);
                    if (findPayment(x.id) == null) continue;
                    rows.add(new Row("receipt", inr(x.amount) + " · " + Session.student(x.studentId).name, x.id + " · " + date(x.date) + " · " + x.mode)
                            .tag(x.refunded ? "Refunded" : "Paid").go("receipt", x.id));
                }
                p.list(rows, "Search receipts", true, "No payments yet");
            }
        }.inMenu());
        add(new Screen("pending-fees", "fees", "A", "hourglass", "Pending / Overdue Dues") {
            @Override public void build(final Page p, String arg) {
                List<Row> rows = new ArrayList<>();
                for (Student x : Session.allStudents()) if (x.due() > 0)
                    rows.add(new Row(x.icon, x.name, x.group + " · Due " + inr(x.due())).tag(x.paid < x.total / 2 ? "Overdue" : "Pending").tone("orange").go("fee-detail", x.id));
                p.list(rows, "Search", true, "No pending dues");
                p.lightButton("Send reminder", new Runnable() {
                    @Override public void run() { p.act.confirm("Send reminders?", "Parents/students with dues will be notified.", "Send", say(p, "Reminders sent (demo)")); }
                });
            }
        }.inMenu());

        add(new Screen("concessions", "fees", "ASP", "medal", "Concession") {
            @Override public String title() { return is("A") ? "Concession Approval" : "Concession Request"; }
            @Override public void build(final Page p, String arg) {
                List<Row> rows = new ArrayList<>();
                for (Request c : Session.mine(Db.concessions)) rows.add(new Row("medal", c.who + " · " + c.detail, c.type + " · " + c.reason).tag(c.status).go("concession", c.id));
                p.rows(rows, "No requests");
                p.section("New request");
                Form f = new Form(p);
                if (is("A")) f.select("who", "Student", array(names(Session.allStudents())), null);
                f.select("type", "Type", s("Scholarship", "Concession", "Discount"), null).plain("amount", "Amount or %", true, "").area("reason", "Reason", true, "")
                        .submit("Submit request", new Form.Submit() {
                    @Override public void ok(Form f) {
                        String who = f.get("who").isEmpty() ? Session.me().name : f.get("who");
                        Db.concessions.add(0, new Request(uid("q"), who, f.get("type"), f.get("amount"), "Pending").reason(f.get("reason")));
                        p.act.refresh(); p.act.toast("Request submitted");
                    }
                });
            }
        }.inMenu());
        add(new Screen("concession", "fees", "ASP", "medal", "Concession Detail") {
            @Override public void build(Page p, String id) {
                Request c = find(Session.mine(Db.concessions), id);
                if (c == null) { p.empty("Request not found"); return; }
                p.banner(c.who, c.type, "medal", "purple", c.status);
                p.kv("Amount", c.detail, "Reason", c.reason, "Status", c.status);
                if (is("A") && c.status.equals("Pending")) approve(p, c);
            }
        });
        add(new Screen("refund", "fees", "A", "repeat", "Refund / Adjustment") {
            @Override public void build(final Page p, String id) {
                final Payment x = findPayment(id);
                if (x == null) { p.empty("Payment not found"); return; }
                p.banner("Refund / Adjustment", x.id + " · " + inr(x.amount), "repeat", "orange");
                new Form(p).number("amt", "Refund amount (₹)", true, "", x.amount).area("reason", "Reason", true, "").submit("Refund", new Form.Submit() {
                    @Override public void ok(Form f) {
                        if (x.refunded) { f.error("amt", "This receipt is already refunded"); return; }
                        final int amount = f.num("amt");
                        if (amount <= 0) { f.error("amt", "Amount must be greater than 0"); return; }
                        p.act.confirm("Confirm refund", inr(amount) + " will be reversed and recorded in audit.", "Refund", new Runnable() {
                            @Override public void run() { x.refunded = true; Session.student(x.studentId).paid -= amount; p.act.back(); p.act.toast("Refund recorded"); }
                        });
                    }
                });
            }
        });
        add(new Screen("fee-reports", "fees", "A", "chart", "Fee Reports") {
            @Override public void build(Page p, String arg) {
                p.ring(75, "Collection progress", "Total: ₹25,00,000\nCollected: ₹18,75,000\nPending: ₹6,25,000");
                String r = p.tabs("frep", of("Collection", "Outstanding", "Concession"));
                if (r.equals("Collection")) p.bars(new String[][]{{"Cash", "30", "₹5,62,500"}, {"UPI", "45", "₹8,43,750"}, {"Card / Online", "25", "₹4,68,750"}});
                else if (r.equals("Outstanding")) p.bars(new String[][]{{word("Class 1-4", "B.Com"), "35", "₹2,18,750"}, {word("Class 5-7", "B.Sc. CS"), "45", "₹2,81,250"}, {word("Class 8-10", "B.A."), "20", "₹1,25,000"}});
                else p.bars(new String[][]{{"Scholarship", "60", "₹1,80,000"}, {"Discount", "40", "₹1,20,000"}});
                export(p);
            }
        }.inMenu());
    }
}
