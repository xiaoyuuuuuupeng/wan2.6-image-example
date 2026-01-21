package com.example.controller;

import com.alibaba.cloud.ai.dashscope.image.DashScopeImageModel;
import com.alibaba.cloud.ai.dashscope.image.DashScopeImageOptions;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.image.Image;
import org.springframework.ai.image.ImageGeneration;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Slf4j
public class ImageGenerationController {

    private final DashScopeImageModel imageModel;

    @GetMapping("/text2image")
    public ResponseEntity<?> text2image(@RequestParam(value = "prompt", defaultValue = "给我一个3张图辣椒炒肉教程") String prompt,
                                        @RequestParam(value = "height", defaultValue = "1024") Integer height,
                                        @RequestParam(value = "width", defaultValue = "1024") Integer width) {

        DashScopeImageOptions options = DashScopeImageOptions.builder()
                .height(height)
                .width(width)
                .n(1)
                //图文混排输出模式 ，仅支持传入一张图像或不传图像
                .enableInterleave(true)
                .build();

        log.info("modeName:{}", imageModel.getOptions().getModel());
        try {
            ImageResponse response = imageModel.call(new ImagePrompt(prompt, options));
            log.info("response:{}", response);
            response.getResults().forEach(result -> log.info("result url:{}", result.getOutput().getUrl()));
            return ResponseEntity.ok(response.getResults().get(0).getOutput().getUrl());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "error", "图像生成失败",
                            "message", e.getMessage(),
                            "timestamp", LocalDateTime.now()
                    ));
        }
    }

    @GetMapping("/image2image")
    public ResponseEntity<?> image2image(@RequestParam(value = "url", defaultValue = "http://wanx.alicdn.com/material/20250318/stylization_all_1.jpeg") String url,
                                         @RequestParam(value = "prompt", defaultValue = "转换成法国绘本风格") String prompt,
                                         @RequestParam(value = "height", defaultValue = "1024") Integer height,
                                         @RequestParam(value = "width", defaultValue = "1024") Integer width) {

        if (url.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "error", "图像生成失败",
                            "message", "url不能为空",
                            "timestamp", LocalDateTime.now()
                    ));
        }
        DashScopeImageOptions options = DashScopeImageOptions.builder()
                .height(height)
                .width(width)
                .function("stylization_all")
                .n(1)
                .baseImageUrl(url)
                .build();

        log.info("modeName:{}", imageModel.getOptions().getModel());
        try {
            ImageResponse response = imageModel.call(new ImagePrompt(prompt, options));
            log.info("response:{}", response);
            response.getResults().forEach(result -> log.info("result url:{}", result.getOutput().getUrl()));
            return ResponseEntity.ok(response.getResults().get(0).getOutput().getUrl());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "error", "图像生成失败",
                            "message", e.getMessage(),
                            "timestamp", LocalDateTime.now()
                    ));
        }
    }


}

