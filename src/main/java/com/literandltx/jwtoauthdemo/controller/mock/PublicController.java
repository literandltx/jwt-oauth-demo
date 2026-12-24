package com.literandltx.jwtoauthdemo.controller.mock;

import com.literandltx.jwtoauthdemo.dto.mock.ApiResponseDto;
import com.literandltx.jwtoauthdemo.dto.mock.MessageResponseDto;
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
