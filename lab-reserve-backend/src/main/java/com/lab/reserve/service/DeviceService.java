package com.lab.reserve.service;

import com.lab.reserve.common.PageResult;
import com.lab.reserve.dto.DeviceRequest;
import com.lab.reserve.entity.Device;
import com.lab.reserve.exception.BusinessException;
import com.lab.reserve.repository.DeviceRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
public class DeviceService {

    private final DeviceRepository deviceRepository;

    public DeviceService(DeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }

    public PageResult<Device> page(int page, int size, Long labId, String keyword) {
        Specification<Device> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (labId != null) {
                predicates.add(cb.equal(root.get("labId"), labId));
            }
            if (StringUtils.hasText(keyword)) {
                String like = "%" + keyword + "%";
                predicates.add(cb.or(
                        cb.like(root.get("deviceName"), like),
                        cb.like(root.get("deviceNo"), like)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<Device> result = deviceRepository.findAll(spec,
                PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "id")));
        return new PageResult<>(result.getTotalElements(), result.getContent(), page, size);
    }

    public List<Device> listByLab(Long labId) {
        return deviceRepository.findByLabId(labId);
    }

    public Device getById(Long id) {
        return deviceRepository.findById(id)
                .orElseThrow(() -> new BusinessException("设备不存在"));
    }

    public Device create(DeviceRequest request) {
        Device device = new Device();
        device.setLabId(request.getLabId());
        device.setDeviceName(request.getDeviceName());
        device.setDeviceNo(request.getDeviceNo());
        device.setStatus(request.getStatus() == null ? "IDLE" : request.getStatus());
        return deviceRepository.save(device);
    }

    public Device update(Long id, DeviceRequest request) {
        Device device = getById(id);
        device.setLabId(request.getLabId());
        device.setDeviceName(request.getDeviceName());
        device.setDeviceNo(request.getDeviceNo());
        if (request.getStatus() != null) {
            device.setStatus(request.getStatus());
        }
        return deviceRepository.save(device);
    }

    public void delete(Long id) {
        if (!deviceRepository.existsById(id)) {
            throw new BusinessException("设备不存在");
        }
        deviceRepository.deleteById(id);
    }
}
