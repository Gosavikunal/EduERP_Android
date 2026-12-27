package com.eduerp.app.ui;

/** Data for one list row. */
public class Row {
    public String icon, title, sub, tag = "", tagTone, tone = "blue", screen, arg;
    public Runnable click;
    public Row(String icon, String title, String sub) { this.icon = icon; this.title = title; this.sub = sub; }
    public Row tag(String t) { tag = t; return this; }
    public Row tag(String t, String toneName) { tag = t; tagTone = toneName; return this; }
    public Row tone(String t) { tone = t; return this; }
    public Row go(String s) { screen = s; return this; }
    public Row go(String s, String a) { screen = s; arg = a; return this; }
    public Row click(Runnable r) { click = r; return this; }
}
