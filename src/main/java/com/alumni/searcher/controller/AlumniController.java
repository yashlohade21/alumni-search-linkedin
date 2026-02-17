package com.alumni.searcher.controller;

import com.alumni.searcher.dto.AlumniDto;
import com.alumni.searcher.dto.AlumniSearchRequest;
import com.alumni.searcher.dto.ApiResponse;
import com.alumni.searcher.service.AlumniService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alumni")
public class AlumniController {

    private final AlumniService alumniService;

    public AlumniController(AlumniService alumniService) {
        this.alumniService = alumniService;
    }

    @PostMapping("/search")
    public ResponseEntity<ApiResponse<List<AlumniDto>>> searchAlumni(
            @Valid @RequestBody AlumniSearchRequest request) {
        List<AlumniDto> results = alumniService.searchAlumni(request);
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<AlumniDto>>> getAllAlumni() {
        List<AlumniDto> alumni = alumniService.getAllAlumni();
        return ResponseEntity.ok(ApiResponse.success(alumni));
    }
}
