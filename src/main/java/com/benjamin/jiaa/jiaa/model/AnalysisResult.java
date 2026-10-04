package com.benjamin.jiaa.jiaa.model;

import java.util.Map;

public class AnalysisResult {
    private double authenticityScore;
    private double metadataScore;
    private double elaPenalty;
    private double noiseScore;
    private double jpegScore;
    private String reasoning;
    private Map<String, Object> metadata;
    private Map<String, Object> elaResult;
    private Map<String, Object> noiseResult;
    private Map<String, Object> jpegResults;

    public double getAuthenticityScore() {
        return authenticityScore;
    }

    public void setAuthenticityScore(double authenticityScore) {
        this.authenticityScore = authenticityScore;
    }
    
    public double getMetadataScore() {
        return metadataScore;
    }
    
    public void setMetadataScore(double metadataScore) {
        this.metadataScore = metadataScore;
    }

    public double getElaPenalty() {
        return elaPenalty;
    }

    public void setElaPenalty(double elaPenalty) {
        this.elaPenalty = elaPenalty;
    }

    public double getNoiseScore() {
        return noiseScore;
    }

    public void setNoiseScore(double noiseScore) {
        this.noiseScore = noiseScore;
    }

    public double getJpegScore() {
        return jpegScore;
    } 

    public void setJpegScore(double jpegScore) {
        this.jpegScore = jpegScore;
    }

    public String getReasoning() {
        return reasoning;
    }

    public void setReasoning(String reasoning) {
        this.reasoning = reasoning;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }   
    
    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }

    public Map<String, Object> getEla() {
        return elaResult;
    }
    
    public void setEla(Map<String, Object> elaResult) {
        this.elaResult = elaResult;
    }
    
    public Map<String, Object> getNoise() {
        return noiseResult;
    }

    public void setNoise(Map<String, Object> noiseResult) {
        this.noiseResult = noiseResult;
    }
    
    public Map<String, Object> getJpegResults() {
        return jpegResults;
    }   

    public void setJpegResults(Map<String, Object> jpegResults) {
        this.jpegResults = jpegResults;
    }

    public String toString() {
        return "AnalysisResult{" +
                "authenticityScore=" + authenticityScore +
                ", metadataScore=" + metadataScore +
                ", elaPenalty=" + elaPenalty +
                ", noiseScore=" + noiseScore +
                ", jpegScore=" + jpegScore +
                ", reasoning='" + reasoning + '\'' +
                ", metadata=" + metadata +
                ", elaResult=" + elaResult +
                ", noiseResult=" + noiseResult +
                ", jpegResults=" + jpegResults +
                '}';
    }
    
}