package com.example.SmartCommunity.dto;

public class DecisionRequest {
    private DecisionDataDTO decisionData;  // 字段名必须与前端一致

    public DecisionDataDTO getDecisionData() { return decisionData; }
    public void setDecisionData(DecisionDataDTO decisionData) { this.decisionData = decisionData; }
}
