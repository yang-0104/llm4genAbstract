package com.yupi.springbootinit.utils.KimiUtils.java_demo;

public enum ChatMessageRole {
    SYSTEM, USER, ASSISTANT;

    public String value() {
        return this.name().toLowerCase();
    }
}
