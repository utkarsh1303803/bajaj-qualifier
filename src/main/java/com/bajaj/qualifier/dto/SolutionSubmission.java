package com.bajaj.qualifier.dto;

public class SolutionSubmission {
    private String finalQuery;

    public SolutionSubmission() {
    }

    public SolutionSubmission(String finalQuery) {
        this.finalQuery = finalQuery;
    }

    public String getFinalQuery() {
        return finalQuery;
    }

    public void setFinalQuery(String finalQuery) {
        this.finalQuery = finalQuery;
    }

    @Override
    public String toString() {
        return "SolutionSubmission{" +
                "finalQuery='" + finalQuery + '\'' +
                '}';
    }
}
