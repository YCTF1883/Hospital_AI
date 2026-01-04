package org.lzr.hospital_ai.service;

import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AiService {

    @Autowired
    private OllamaChatModel chatModel;

    public String consult(String message) {
        // 构建智能导诊的提示词
        String prompt = "你是医院的智能导诊助手，专门为患者提供症状分析和科室推荐服务。" +
                "请根据患者描述的症状，提供可能的疾病分析和建议就诊的科室，你的回答要分类，结构明确，换行。" +
                "如果症状严重，请建议立即就医。患者症状：" + message;
        return chatModel.call(prompt);
    }

}