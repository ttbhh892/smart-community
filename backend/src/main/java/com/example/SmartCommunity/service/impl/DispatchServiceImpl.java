package com.example.SmartCommunity.service.impl;

import com.example.SmartCommunity.model.BestNodeInfo;
import com.example.SmartCommunity.service.DispatchService;
import org.codehaus.jettison.json.JSONArray;
import org.codehaus.jettison.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class DispatchServiceImpl implements DispatchService {

    @Value("${flask.nodes}")
    private List<String> flaskNodes; // e.g. ["http://192.168.1.101:1676", "http://192.168.1.102:1676"]
    @Value("${flask.chat_nodes}")
    private List<String> chatNodes;
    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public BestNodeInfo searchChatUrl() {
        String bestIp = null;
        double minLoad = Double.MAX_VALUE;

        for (String node : chatNodes) {
            try {
                String url = node + "/gpu";
                ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

                if (response.getStatusCode().is2xxSuccessful()) {
                    JSONObject json = new JSONObject(response.getBody());
                    JSONArray gpus = json.getJSONArray("gpus");

                    double avgGpuUsage = 0;
                    for (int i = 0; i < gpus.length(); i++) {
                        String status = gpus.getJSONObject(i).getString("status");
                        String[] parts = status.split(",");
                        String utilStr = parts[2].trim(); // e.g., "45 %"
                        double util = Double.parseDouble(utilStr.replace(" %", ""));
                        avgGpuUsage += util;
                    }

                    avgGpuUsage /= gpus.length();

                    if (avgGpuUsage < minLoad) {
                        minLoad = avgGpuUsage;
                        bestIp = node;
                    }
                }
            } catch (Exception e) {
                System.err.println("Failed to query node: " + node + ", error: " + e.getMessage());
            }
        }

        if (bestIp == null) {
            return new BestNodeInfo("http://default-backup-node:1676", -1);
        } else {
            Matcher m = Pattern.compile(":(\\d+)$").matcher(bestIp);
            String resIp=m.find() ? bestIp.replaceAll(":(\\d+)$", ":" + (Integer.parseInt(m.group(1)) + 1000)) : bestIp;
            return new BestNodeInfo(resIp, minLoad);
        }
    }
    @Override
    public BestNodeInfo searchVideoUrl() {
        String bestIp = null;
        double minLoad = Double.MAX_VALUE;

        for (String node : flaskNodes) {
            try {
                String url = node + "/gpu";
                ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

                if (response.getStatusCode().is2xxSuccessful()) {
                    JSONObject json = new JSONObject(response.getBody());
                    JSONArray gpus = json.getJSONArray("gpus");

                    double avgGpuUsage = 0;
                    for (int i = 0; i < gpus.length(); i++) {
                        String status = gpus.getJSONObject(i).getString("status");
                        String[] parts = status.split(",");
                        String utilStr = parts[2].trim(); // e.g., "45 %"
                        double util = Double.parseDouble(utilStr.replace(" %", ""));
                        avgGpuUsage += util;
                    }

                    avgGpuUsage /= gpus.length();

                    if (avgGpuUsage < minLoad) {
                        minLoad = avgGpuUsage;
                        bestIp = node;
                    }
                }
            } catch (Exception e) {
                System.err.println("Failed to query node: " + node + ", error: " + e.getMessage());
            }
        }

        if (bestIp == null) {
            return new BestNodeInfo("http://default-backup-node:1676", -1);
        } else {
            return new BestNodeInfo(bestIp, minLoad);
        }
    }
}
