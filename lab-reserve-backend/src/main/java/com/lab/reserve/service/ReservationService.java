package com.lab.reserve.service;

import com.lab.reserve.common.PageResult;
import com.lab.reserve.dto.ApproveRequest;
import com.lab.reserve.dto.ReservationRequest;
import com.lab.reserve.entity.Reservation;
import com.lab.reserve.entity.ReservationDevice;
import com.lab.reserve.exception.BusinessException;
import com.lab.reserve.repository.ReservationDeviceRepository;
import com.lab.reserve.repository.ReservationRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 预约服务：包含状态流转（PENDING -> APPROVED/REJECTED -> COMPLETED）
 * 以及数据归属校验（普通用户只能操作自己的预约）
 */
@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ReservationDeviceRepository reservationDeviceRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              ReservationDeviceRepository reservationDeviceRepository) {
        this.reservationRepository = reservationRepository;
        this.reservationDeviceRepository = reservationDeviceRepository;
    }

    /**
     * 分页 + 状态/关键词筛选。
     * @param ownerOnly true 时仅查询当前用户自己的预约（普通学生），管理员可查全部。
     */
    public PageResult<Reservation> page(int page, int size, String status, String keyword,
                                        Long currentUserId, boolean ownerOnly) {
        Specification<Reservation> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (ownerOnly && currentUserId != null) {
                predicates.add(cb.equal(root.get("userId"), currentUserId));
            }
            if (StringUtils.hasText(status)) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (StringUtils.hasText(keyword)) {
                predicates.add(cb.like(root.get("title"), "%" + keyword + "%"));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<Reservation> result = reservationRepository.findAll(spec,
                PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "id")));
        return new PageResult<>(result.getTotalElements(), result.getContent(), page, size);
    }

    public Reservation getById(Long id, Long currentUserId, boolean ownerOnly) {
        Reservation r = reservationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("预约不存在"));
        // 数据归属校验：普通用户只能查看自己的预约
        if (ownerOnly && !r.getUserId().equals(currentUserId)) {
            throw new BusinessException(403, "无权访问他人数据");
        }
        return r;
    }

    @Transactional
    public Reservation create(ReservationRequest request, Long currentUserId) {
        if (request.getEndTime() != null && request.getStartTime() != null
                && !request.getEndTime().isAfter(request.getStartTime())) {
            throw new BusinessException("结束时间必须晚于开始时间");
        }
        Reservation r = new Reservation();
        r.setUserId(currentUserId);
        r.setLabId(request.getLabId());
        r.setTitle(request.getTitle());
        r.setStartTime(request.getStartTime());
        r.setEndTime(request.getEndTime());
        r.setPurpose(request.getPurpose());
        r.setStatus("PENDING");
        reservationRepository.save(r);

        if (request.getDeviceIds() != null) {
            for (Long deviceId : request.getDeviceIds()) {
                ReservationDevice rd = new ReservationDevice();
                rd.setReservationId(r.getId());
                rd.setDeviceId(deviceId);
                reservationDeviceRepository.save(rd);
            }
        }
        return r;
    }

    /**
     * 状态流转：只有审批人（管理员）可操作，且流转必须合法。
     * PENDING -> APPROVED / REJECTED；APPROVED -> COMPLETED。
     */
    @Transactional
    public Reservation approve(Long id, ApproveRequest request, Long approverId) {
        Reservation r = reservationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("预约不存在"));

        String action = request.getAction();
        String status = r.getStatus();
        if ("APPROVED".equals(action)) {
            if (!"PENDING".equals(status)) {
                throw new BusinessException("仅待审批状态的预约可以审批通过");
            }
            r.setStatus("APPROVED");
        } else if ("REJECTED".equals(action)) {
            if (!"PENDING".equals(status)) {
                throw new BusinessException("仅待审批状态的预约可以驳回");
            }
            r.setStatus("REJECTED");
        } else if ("COMPLETED".equals(action)) {
            if (!"APPROVED".equals(status)) {
                throw new BusinessException("仅已通过的预约可以标记完成");
            }
            r.setStatus("COMPLETED");
        } else {
            throw new BusinessException("非法的审批动作");
        }
        r.setApproverId(approverId);
        r.setApproveComment(request.getComment());
        return reservationRepository.save(r);
    }

    /**
     * 删除预约：普通用户只能删除自己的预约
     */
    @Transactional
    public void delete(Long id, Long currentUserId, boolean ownerOnly) {
        Reservation r = reservationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("预约不存在"));
        if (ownerOnly && !r.getUserId().equals(currentUserId)) {
            throw new BusinessException(403, "无权删除他人数据");
        }
        reservationDeviceRepository.deleteByReservationId(id);
        reservationRepository.deleteById(id);
    }
}
