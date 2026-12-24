package com.literandltx.jwtoauthdemo.controller;

import com.literandltx.jwtoauthdemo.dto.ApiResponseDto;
import com.literandltx.jwtoauthdemo.dto.MessageResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/public")
public class PublicController {

    @GetMapping("/news")
    public ResponseEntity<ApiResponseDto<MessageResponseDto>> findNews() {
        MessageResponseDto payload = new MessageResponseDto("This is public content");
        return ResponseEntity.ok(ApiResponseDto.success(payload));
    }

}
