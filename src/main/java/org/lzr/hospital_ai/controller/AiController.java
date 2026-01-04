package org.lzr.hospital_ai.controller;

import org.lzr.hospital_ai.common.Result;

import org.lzr.hospital_ai.service.AiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin
public class AiController {

    @Autowired
    private AiService aiService;

    @GetMapping("/consult")
    public Result<String> consult(@RequestParam String message) {
        // 调用AI服务
        String response = aiService.consult(message);
        return Result.success(response);
    }
}