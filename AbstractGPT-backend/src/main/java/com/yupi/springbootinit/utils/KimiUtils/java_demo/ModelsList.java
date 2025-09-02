package com.yupi.springbootinit.utils.KimiUtils.java_demo;

import java.util.List;

public class ModelsList {
    private List<Model> data;

    public List<Model> getData() {
        return data;
    }

    public void setData(List<Model> data) {
        this.data = data;
    }

    public ModelsList(List<Model> data) {
        this.data = data;
    }
}
