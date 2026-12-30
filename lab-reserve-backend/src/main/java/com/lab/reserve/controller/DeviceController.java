package com.lab.reserve.controller;

import com.lab.reserve.common.ApiResponse;
import com.lab.reserve.common.PageResult;
import com.lab.reserve.dto.DeviceRequest;
import com.lab.reserve.entity.Device;
import com.lab.reserve.service.DeviceService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('device:list')")
    public ApiResponse<PageResult<Device>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long labId,
            @RequestParam(required = false) String keyword) {
        return ApiResponse.success(deviceService.page(page, size, labId, keyword));
    }

    @GetMapping("/lab/{labId}")
    @PreAuthorize("hasAuthority('device:list')")
    public ApiResponse<List<Device>> listByLab(@PathVariable Long labId) {
        return ApiResponse.success(deviceService.listByLab(labId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('device:list')")
    public ApiResponse<Device> get(@PathVariable Long id) {
        return ApiResponse.success(deviceService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('device:manage')")
    public ApiResponse<Device> create(@Valid @RequestBody DeviceRequest request) {
        return ApiResponse.success(deviceService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('device:manage')")
    public ApiResponse<Device> update(@PathVariable Long id, @Valid @RequestBody DeviceRequest request) {
        return ApiResponse.success(deviceService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('device:manage')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        deviceService.delete(id);
        return ApiResponse.success();
    }
}
