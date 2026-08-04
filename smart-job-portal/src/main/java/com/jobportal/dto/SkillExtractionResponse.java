package com.jobportal.dto;

import java.util.List;

public class SkillExtractionResponse {
    private List<String> extractedSkills;
    private int totalSkillsFound;
    private String parsedSummary;

    public SkillExtractionResponse() {}

    public SkillExtractionResponse(List<String> extractedSkills, int totalSkillsFound, String parsedSummary) {
        this.extractedSkills = extractedSkills;
        this.totalSkillsFound = totalSkillsFound;
        this.parsedSummary = parsedSummary;
    }

    public List<String> getExtractedSkills() { return extractedSkills; }
    public void setExtractedSkills(List<String> extractedSkills) { this.extractedSkills = extractedSkills; }

    public int getTotalSkillsFound() { return totalSkillsFound; }
    public void setTotalSkillsFound(int totalSkillsFound) { this.totalSkillsFound = totalSkillsFound; }

    public String getParsedSummary() { return parsedSummary; }
    public void setParsedSummary(String parsedSummary) { this.parsedSummary = parsedSummary; }
}
