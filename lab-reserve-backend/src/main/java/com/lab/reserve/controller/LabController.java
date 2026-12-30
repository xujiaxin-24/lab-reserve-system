package com.lab.reserve.controller;

import com.lab.reserve.common.ApiResponse;
import com.lab.reserve.common.PageResult;
import com.lab.reserve.dto.LabRequest;
import com.lab.reserve.entity.Lab;
import com.lab.reserve.service.LabService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/labs")
public class LabController {

    private final LabService labService;

    public LabController(LabService labService) {
        this.labService = labService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('lab:list')")
    public ApiResponse<PageResult<Lab>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        return ApiResponse.success(labService.page(page, size, keyword));
    }

    @GetMapping("/all")
    @PreAuthorize("hasAuthority('lab:list')")
    public ApiResponse<List<Lab>> listAll() {
        return ApiResponse.success(labService.listAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('lab:list')")
    public ApiResponse<Lab> get(@PathVariable Long id) {
        return ApiResponse.success(labService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('lab:manage')")
    public ApiResponse<Lab> create(@Valid @RequestBody LabRequest request) {
        return ApiResponse.success(labService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('lab:manage')")
    public ApiResponse<Lab> update(@PathVariable Long id, @Valid @RequestBody LabRequest request) {
        return ApiResponse.success(labService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('lab:manage')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        labService.delete(id);
        return ApiResponse.success();
    }
}
