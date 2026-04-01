package com.example.tpinterface.model;

public class Note {

    private String matiere;
    private float score;

    public Note(String matiere, float score) {
        this.matiere = matiere;
        this.score = score;
    }

    public String getMatiere() {
        return matiere;
    }

    public float getScore() {
        return score;
    }
}