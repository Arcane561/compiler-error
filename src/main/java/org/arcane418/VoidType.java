package org.arcane418;

public class VoidType {

    public static final VoidType INSTANCE = new VoidType();

    private VoidType() {

    }

    private final String getData() {
        return "";
    }
}