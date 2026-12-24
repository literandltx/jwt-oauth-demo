package com.literandltx.jwtoauthdemo.controller.mock;

import com.literandltx.jwtoauthdemo.dto.mock.ApiResponseDto;
import com.literandltx.jwtoauthdemo.dto.mock.StatsResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin")
public class AdminController {

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDto<StatsResponseDto>> stats() {
        StatsResponseDto payload = new StatsResponseDto("This is stats content");
        return ResponseEntity.ok(ApiResponseDto.success(payload));
    }

}
