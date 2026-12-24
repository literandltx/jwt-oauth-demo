package com.literandltx.jwtoauthdemo.controller;

import com.literandltx.jwtoauthdemo.dto.ApiResponseDto;
import com.literandltx.jwtoauthdemo.dto.StatsResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin")
public class AdminController {

    @GetMapping("/stats")
//    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDto<StatsResponseDto>> stats() {
        StatsResponseDto payload = new StatsResponseDto("This is stats content");
        return ResponseEntity.ok(ApiResponseDto.success(payload));
    }

}
