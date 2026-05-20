package org.example.domain;
public abstract class Stakeholder {
    protected String ruc;
    protected String name;
    public Stakeholder(String ruc, String name) {
        this.ruc = ruc;
        this.name = name;
    }
}