package com.example.SmartCommunity.model;

public class BestNodeInfo {
    private String ip;
    private double gpuUsage;

    public BestNodeInfo(String ip, double gpuUsage) {
        this.ip = ip;
        this.gpuUsage = gpuUsage;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public double getGpuUsage() {
        return gpuUsage;
    }

    public void setGpuUsage(double gpuUsage) {
        this.gpuUsage = gpuUsage;
    }

    @Override
    public String toString() {
        return "BestNodeInfo{" +
                "ip='" + ip + '\'' +
                ", gpuUsage=" + gpuUsage +
                '}';
    }
}
