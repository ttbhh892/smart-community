package com.example.SmartCommunity.util.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

class Qwen2GeneratorTest {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Test
    void preservesOrdinaryAnswerCompletely() {
        String answer = "你可以进入报修管理，填写标题、类别、故障描述和地址后提交。";

        assertEquals(answer, Qwen2Generator.extractFinalAnswer(answer));
    }

    @Test
    void removesThinkBlockAndKeepsFinalAnswer() {
        String response = "<think>需要根据知识库组织步骤。</think>\n请进入报修页面并填写完整信息。";

        assertEquals("请进入报修页面并填写完整信息。", Qwen2Generator.extractFinalAnswer(response));
    }

    @Test
    void extractsExplicitFinalAnswerTag() {
        String response = "<reasoning>内部推理</reasoning><final_answer>请先确认报修地址。</final_answer>";

        assertEquals("请先确认报修地址。", Qwen2Generator.extractFinalAnswer(response));
    }

    @Test
    void parsesArrayContent() throws Exception {
        JsonNode response = MAPPER.readTree("""
                {"choices":[{"message":{"content":[{"type":"text","text":"完整回答"}]}}]}
                """);

        assertEquals("完整回答", Qwen2Generator.extractAssistantContent(response));
    }

    @Test
    void rejectsNullContentInsteadOfSavingLiteralNull() throws Exception {
        JsonNode response = MAPPER.readTree("""
                {"model":"free-model","choices":[{"finish_reason":"length","message":{"content":null,"reasoning":"..."}}]}
                """);

        assertThrows(
                IllegalStateException.class,
                () -> Qwen2Generator.extractAssistantContent(response));
    }
}
