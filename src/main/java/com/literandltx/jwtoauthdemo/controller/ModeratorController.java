package com.literandltx.jwtoauthdemo.controller;

import com.literandltx.jwtoauthdemo.dto.ApiResponseDto;
import com.literandltx.jwtoauthdemo.dto.ReportResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/moderation")
public class ModeratorController {

    @GetMapping("/reports")
//    @PreAuthorize("hasRole('MODERATOR')")
    public ResponseEntity<ApiResponseDto<ReportResponseDto>> findNews() {
        ReportResponseDto payload = new ReportResponseDto("List of reports");
        return ResponseEntity.ok(ApiResponseDto.success(payload));
    }

}
