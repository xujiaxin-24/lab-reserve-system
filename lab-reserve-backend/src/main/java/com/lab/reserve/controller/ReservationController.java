package com.lab.reserve.controller;

import com.lab.reserve.common.ApiResponse;
import com.lab.reserve.common.PageResult;
import com.lab.reserve.dto.ApproveRequest;
import com.lab.reserve.dto.ReservationRequest;
import com.lab.reserve.entity.Reservation;
import com.lab.reserve.security.CurrentUser;
import com.lab.reserve.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final CurrentUser currentUser;

    public ReservationController(ReservationService reservationService, CurrentUser currentUser) {
        this.reservationService = reservationService;
        this.currentUser = currentUser;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('reservation:list')")
    public ApiResponse<PageResult<Reservation>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        return ApiResponse.success(reservationService.page(page, size, status, keyword,
                currentUser.id(), isStudentOnly()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('reservation:list')")
    public ApiResponse<Reservation> get(@PathVariable Long id) {
        return ApiResponse.success(reservationService.getById(id, currentUser.id(), isStudentOnly()));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('reservation:create')")
    public ApiResponse<Reservation> create(@Valid @RequestBody ReservationRequest request) {
        return ApiResponse.success(reservationService.create(request, currentUser.id()));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('reservation:approve')")
    public ApiResponse<Reservation> approve(@PathVariable Long id, @Valid @RequestBody ApproveRequest request) {
        return ApiResponse.success(reservationService.approve(id, request, currentUser.id()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('reservation:delete')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        reservationService.delete(id, currentUser.id(), isStudentOnly());
        return ApiResponse.success();
    }

    /**
     * 判断当前用户是否仅拥有学生权限（即没有审批权），据此做数据归属校验。
     */
    private boolean isStudentOnly() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return true;
        }
        boolean hasApprove = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("reservation:approve"));
        return !hasApprove;
    }
}
