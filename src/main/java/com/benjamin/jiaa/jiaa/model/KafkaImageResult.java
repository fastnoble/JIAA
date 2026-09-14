package com.benjamin.jiaa.jiaa.model;

public class KafkaImageResult {
    private String requestId;
    private AnalysisResult analysis;

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public AnalysisResult getAnalysis() {
        return analysis;
    }

    public void setAnalysis(AnalysisResult analysis) {
        this.analysis = analysis;
    }

}
