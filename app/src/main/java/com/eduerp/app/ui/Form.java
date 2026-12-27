package com.eduerp.app.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import com.eduerp.app.MainActivity;
import com.eduerp.app.R;
import com.eduerp.app.data.Db;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Card with fields, validation, Cancel and Submit. */
public class Form {
    public interface Submit { void ok(Form f); }

    private interface Reader { String read(); }
    private static class Field {
        View box, input; Reader reader; boolean required; String kind; int max = -1;
    }

    private final Page p;
    private final MainActivity act;
    private final LinearLayout card;
    private final Map<String, Field> fields = new LinkedHashMap<>();
    private final Map<String, Boolean> switches = new HashMap<>();
    private boolean failed, busy;

    public Form(Page p) { this.p = p; this.act = p.act; this.card = p.card(); card.setPadding(p.dp(18), p.dp(18), p.dp(18), p.dp(18)); }

    private Field field(String name, String label, boolean required, String kind, View input) {
        View box = p.inflate(R.layout.view_field, card);
        ((TextView) box.findViewById(R.id.label)).setText(required ? label + " *" : label);
        ((FrameLayout) box.findViewById(R.id.holder)).addView(input);
        card.addView(box);
        Field f = new Field();
        f.box = box; f.input = input; f.required = required; f.kind = kind;
        fields.put(name, f);
        return f;
    }
    private EditText edit(String value, int type) {
        EditText e = new EditText(act);
        e.setText(value == null ? "" : value);
        e.setTextSize(13); e.setTextColor(Ui.INK); e.setTypeface(Ui.font(act, "regular"));
        e.setInputType(type);
        e.setBackgroundResource(R.drawable.bg_field);
        e.setMinHeight(p.dp(48));
        e.setPadding(p.dp(14), p.dp(10), p.dp(14), p.dp(10));
        e.setLayoutParams(new FrameLayout.LayoutParams(-1, -2));
        return e;
    }
    private Form textField(String name, String label, boolean req, String value, int type, String kind) {
        final EditText e = edit(value, type);
        Field f = field(name, label, req, kind, e);
        f.reader = new Reader() { @Override public String read() { return e.getText().toString().trim(); } };
        return this;
    }
    public Form text(String name, String label, boolean req, String value) {
        return textField(name, label, req, value, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, "text");
    }
    public Form plain(String name, String label, boolean req, String value) { return textField(name, label, req, value, InputType.TYPE_CLASS_TEXT, "text"); }
    public Form number(String name, String label, boolean req, String value) { return textField(name, label, req, value, InputType.TYPE_CLASS_NUMBER, "number"); }
    public Form number(String name, String label, boolean req, String value, int max) {
        number(name, label, req, value); fields.get(name).max = max; return this;
    }
    public Form password(String name, String label, String value) {
        textField(name, label, true, value, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, "password");
        ((EditText) fields.get(name).input).setTypeface(Ui.font(act, "regular"));
        return this;
    }
    public Form phone(String name, String label, boolean req, String value) { return textField(name, label, req, value, InputType.TYPE_CLASS_PHONE, "phone"); }
    public Form email(String name, String label) { return textField(name, label, false, "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, "email"); }
    public Form area(String name, String label, boolean req, String value) {
        textField(name, label, req, value, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, "area");
        EditText e = (EditText) fields.get(name).input;
        e.setMinLines(3); e.setGravity(Gravity.TOP);
        return this;
    }
    public Form select(String name, String label, String[] options, String value) {
        final Spinner s = new Spinner(act);
        ArrayAdapter<String> a = new ArrayAdapter<>(act, android.R.layout.simple_spinner_item, options);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        s.setAdapter(a);
        for (int i = 0; i < options.length; i++) if (options[i].equals(value)) s.setSelection(i);
        s.setBackgroundResource(R.drawable.bg_field);
        s.setMinimumHeight(p.dp(48));
        s.setLayoutParams(new FrameLayout.LayoutParams(-1, p.dp(48)));
        Field f = field(name, label, false, "select", s);
        f.reader = new Reader() { @Override public String read() { Object o = s.getSelectedItem(); return o == null ? "" : o.toString(); } };
        return this;
    }
    public Form date(String name, String label, boolean req, String value) {
        final String[] val = {value == null ? "" : value};
        final EditText e = edit(val[0].isEmpty() ? "" : Ui.date(val[0]), InputType.TYPE_NULL);
        e.setHint("Select date"); e.setFocusable(false);
        e.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String[] d = (val[0].isEmpty() ? Db.TODAY : val[0]).split("-");
                new DatePickerDialog(act, new DatePickerDialog.OnDateSetListener() {
                    @Override public void onDateSet(DatePicker picker, int y, int m, int day) {
                        val[0] = String.format(Locale.ENGLISH, "%04d-%02d-%02d", y, m + 1, day);
                        e.setText(Ui.date(val[0]));
                    }
                }, Integer.parseInt(d[0]), Integer.parseInt(d[1]) - 1, Integer.parseInt(d[2])).show();
            }
        });
        Field f = field(name, label, req, "date", e);
        f.reader = new Reader() { @Override public String read() { return val[0]; } };
        return this;
    }
    public Form time(String name, String label, String value) {
        final EditText e = edit(value, InputType.TYPE_NULL);
        e.setFocusable(false);
        e.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                new TimePickerDialog(act, new TimePickerDialog.OnTimeSetListener() {
                    @Override public void onTimeSet(TimePicker picker, int h, int m) { e.setText(String.format(Locale.ENGLISH, "%02d:%02d", h, m)); }
                }, 9, 0, true).show();
            }
        });
        Field f = field(name, label, true, "time", e);
        f.reader = new Reader() { @Override public String read() { return e.getText().toString(); } };
        return this;
    }
    public Form file(String name, String label, boolean req) {
        final String[] picked = {""};
        LinearLayout drop = Ui.box(act, true);
        drop.setGravity(Gravity.CENTER_VERTICAL);
        drop.setPadding(p.dp(12), p.dp(12), p.dp(12), p.dp(12));
        drop.setBackgroundResource(R.drawable.bg_drop);
        ImageView i = new ImageView(act); Ui.icon(i, "openfolder");
        drop.addView(i, Ui.lp(p.dp(42), p.dp(42)));
        LinearLayout t = Ui.box(act, false); t.setPadding(p.dp(12), 0, 0, 0);
        final TextView title = Ui.text(act, "Tap to choose a file", 12, Ui.INK, "bold");
        t.addView(title);
        TextView sub = Ui.text(act, "PDF / JPG / PNG / CSV · max 5 MB", 10, Ui.MUTED, "regular"); sub.setPadding(0, p.dp(4), 0, 0);
        t.addView(sub);
        drop.addView(t, Ui.weight());
        drop.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                act.pickFile(new MainActivity.FilePicked() {
                    @Override public void onFile(String fileName) { picked[0] = fileName; title.setText(fileName); }
                });
            }
        });
        drop.setLayoutParams(new FrameLayout.LayoutParams(-1, -2));
        Field f = field(name, label, req, "file", drop);
        f.reader = new Reader() { @Override public String read() { return picked[0]; } };
        return this;
    }
    public Form check(final String name, String label, boolean on) {
        CheckBox c = new CheckBox(act);
        c.setText(label); c.setChecked(on);
        c.setTextSize(12); c.setTextColor(Ui.INK); c.setTypeface(Ui.font(act, "bold"));
        c.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        c.setTextDirection(View.TEXT_DIRECTION_LTR);
        c.setPadding(0, p.dp(10), 0, p.dp(10));
        switches.put(name, on);
        c.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(android.widget.CompoundButton b, boolean checked) { switches.put(name, checked); }
        });
        card.addView(c, Ui.lp(-1, -2));
        return this;
    }
    public Form info(String label, String text) {
        TextView t = Ui.text(act, label + ": " + text, 11, Ui.tone("purple")[2], "bold");
        t.setPadding(p.dp(12), p.dp(10), p.dp(12), p.dp(10));
        t.setBackground(Ui.round(Ui.tone("purple")[0], p.dp(14)));
        LinearLayout.LayoutParams lp = Ui.lp(-1, -2); lp.bottomMargin = p.dp(14);
        card.addView(t, lp);
        return this;
    }

    public Form submit(String label, final Submit handler) { return submit(label, true, handler); }
    public Form submit(String label, boolean cancel, final Submit handler) {
        LinearLayout l = Ui.box(act, true);
        if (cancel) {
            TextView c = p.buttonView("Cancel", "light", new Runnable() { @Override public void run() { act.back(); } });
            c.setBackgroundResource(R.drawable.bg_field); c.setElevation(0);
            LinearLayout.LayoutParams lp = Ui.weight(); lp.rightMargin = p.dp(10);
            l.addView(c, lp);
        }
        final TextView ok = p.buttonView(label, "", new Runnable() {
            @Override public void run() {
                if (busy || !validate()) return;          // duplicate submission guard
                busy = true;
                handler.ok(Form.this);
                card.postDelayed(new Runnable() { @Override public void run() { busy = false; } }, 600);
            }
        });
        l.addView(ok, Ui.weight());
        LinearLayout.LayoutParams lp = Ui.lp(-1, -2); lp.topMargin = p.dp(4);
        card.addView(l, lp);
        return this;
    }

    private boolean validate() {
        failed = false;
        for (Field f : fields.values()) {
            f.box.findViewById(R.id.error).setVisibility(View.GONE);
            if (f.input instanceof EditText) f.input.setBackgroundResource(R.drawable.bg_field);
        }
        for (Map.Entry<String, Field> e : fields.entrySet()) {
            Field f = e.getValue();
            String v = f.reader.read(), n = e.getKey();
            if (f.required && (v.isEmpty() || v.equals("Select"))) { error(n, "This field is required"); continue; }
            if (v.isEmpty()) continue;
            if (f.kind.equals("email") && !v.matches("^\\S+@\\S+\\.\\S+$")) error(n, "Enter a valid email");
            if (f.kind.equals("phone") && v.replaceAll("\\D", "").length() != 10) error(n, "Enter a 10 digit mobile number");
            if (f.kind.equals("number")) {
                if (!v.matches("\\d{1,8}")) error(n, "Enter a valid number");
                else if (f.max >= 0 && Integer.parseInt(v) > f.max) error(n, "Allowed range is 0 to " + f.max);
            }
        }
        return !failed;
    }
    public void error(String name, String message) {
        failed = true;
        Field f = fields.get(name);
        if (f == null) { act.toast(message); return; }
        TextView t = (TextView) f.box.findViewById(R.id.error);
        t.setText(message); t.setVisibility(View.VISIBLE);
        if (f.input instanceof EditText) f.input.setBackgroundResource(R.drawable.bg_field_error);
    }
    public String get(String name) { Field f = fields.get(name); return f == null ? "" : f.reader.read(); }
    public int num(String name) { String v = get(name); return v.matches("\\d{1,8}") ? Integer.parseInt(v) : 0; }
    public boolean isOn(String name) { return switches.containsKey(name) && switches.get(name); }
    public List<String> checked() {
        List<String> out = new ArrayList<>();
        for (Map.Entry<String, Boolean> e : switches.entrySet()) if (e.getValue()) out.add(e.getKey());
        return out;
    }
}
