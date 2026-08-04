package com.jobportal.dto;

import java.util.List;

public class MatchScoreResponse {
    private int matchScorePercentage;
    private List<String> matchedSkills;
    private List<String> missingSkills;
    private String recommendationSummary;

    public MatchScoreResponse() {}

    public MatchScoreResponse(int matchScorePercentage, List<String> matchedSkills, List<String> missingSkills, String recommendationSummary) {
        this.matchScorePercentage = matchScorePercentage;
        this.matchedSkills = matchedSkills;
        this.missingSkills = missingSkills;
        this.recommendationSummary = recommendationSummary;
    }

    public int getMatchScorePercentage() { return matchScorePercentage; }
    public void setMatchScorePercentage(int matchScorePercentage) { this.matchScorePercentage = matchScorePercentage; }

    public List<String> getMatchedSkills() { return matchedSkills; }
    public void setMatchedSkills(List<String> matchedSkills) { this.matchedSkills = matchedSkills; }

    public List<String> getMissingSkills() { return missingSkills; }
    public void setMissingSkills(List<String> missingSkills) { this.missingSkills = missingSkills; }

    public String getRecommendationSummary() { return recommendationSummary; }
    public void setRecommendationSummary(String recommendationSummary) { this.recommendationSummary = recommendationSummary; }
}
