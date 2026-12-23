package com.example.SmartCommunity.agent;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

@Service
public class AgentKnowledgeService {
    private final List<KnowledgeChunk> chunks;

    public AgentKnowledgeService() throws IOException {
        String content = new ClassPathResource("knowledge/community-knowledge.md")
                .getContentAsString(StandardCharsets.UTF_8);
        this.chunks = parse(content);
    }

    public List<String> retrieve(String query, int limit) {
        return chunks.stream()
                .map(chunk -> new ScoredChunk(chunk, score(query, chunk)))
                .filter(item -> item.score() > 0)
                .sorted(Comparator.comparingInt(ScoredChunk::score).reversed())
                .limit(limit)
                .map(item -> item.chunk().content())
                .toList();
    }

    private int score(String query, KnowledgeChunk chunk) {
        String normalized = query == null ? "" : query.toLowerCase();
        return (int) chunk.keywords().stream().filter(normalized::contains).count();
    }

    private List<KnowledgeChunk> parse(String content) {
        List<KnowledgeChunk> result = new ArrayList<>();
        for (String block : content.split("(?m)^## ")) {
            if (block.isBlank() || !block.contains("\n")) continue;
            String title = block.substring(0, block.indexOf('\n')).trim();
            String body = block.substring(block.indexOf('\n') + 1).trim();
            String firstLine = body.lines().findFirst().orElse("");
            List<String> keywords = firstLine.startsWith("关键词：")
                    ? Arrays.stream(firstLine.substring(4).split("、")).map(String::trim).toList()
                    : List.of(title);
            result.add(new KnowledgeChunk(keywords, "【" + title + "】\n" + body));
        }
        return result;
    }

    private record KnowledgeChunk(List<String> keywords, String content) {}
    private record ScoredChunk(KnowledgeChunk chunk, int score) {}
}
