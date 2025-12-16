package com.example.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "json_data")
public class JsonData {

    @Id
    private String id;

    @Column(columnDefinition = "TEXT")
    private String data;

    public JsonData() {}

    public JsonData(String id, String data) {
        this.id = id;
        this.data = data;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }
}

