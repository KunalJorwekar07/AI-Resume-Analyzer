package com.resumeanalyser.Api.model;

import java.util.List;
import java.util.Map;

// This is the model you provided, included here for completeness.
public class ResumeModel {
    private int atsScore;
    private Map<String, Boolean> checklist;
    private List<String> recommendations;
    private Map<String, String> extractedData;

    // Getters and Setters
    public int getAtsScore() { return atsScore; }
    public void setAtsScore(int atsScore) { this.atsScore = atsScore; }
    public Map<String, Boolean> getChecklist() { return checklist; }
    public void setChecklist(Map<String, Boolean> checklist) { this.checklist = checklist; }
    public List<String> getRecommendations() { return recommendations; }
    public void setRecommendations(List<String> recommendations) { this.recommendations = recommendations; }
    public Map<String, String> getExtractedData() { return extractedData; }
    public void setExtractedData(Map<String, String> extractedData) { this.extractedData = extractedData; }
}