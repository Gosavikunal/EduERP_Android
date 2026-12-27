package com.eduerp.app.ui;

import com.eduerp.app.data.Session;

/** One screen: who may open it and what it shows. */
public abstract class Screen {
    public final String id, module, roles, icon;
    public String onlyInst;          // "school" or "college", null = both
    public boolean menu, open;       // menu: tile on module page. open: no login needed
    private final String title;

    public Screen(String id, String module, String roles, String icon, String title) {
        this.id = id; this.module = module; this.roles = roles; this.icon = icon; this.title = title;
    }
    public String title() { return title; }
    public String roles() { return roles; }
    public boolean allowed() {
        if (onlyInst != null && !onlyInst.equals(Session.inst)) return false;
        return open || roles().contains(Session.code());
    }
    public Screen inMenu() { menu = true; return this; }
    public Screen only(String inst) { onlyInst = inst; return this; }
    public Screen noLogin() { open = true; return this; }
    public abstract void build(Page p, String arg);
}
