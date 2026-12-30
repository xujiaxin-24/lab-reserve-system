package com.lab.reserve.service;

import com.lab.reserve.common.PageResult;
import com.lab.reserve.dto.LabRequest;
import com.lab.reserve.entity.Lab;
import com.lab.reserve.exception.BusinessException;
import com.lab.reserve.repository.LabRepository;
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
public class LabService {

    private final LabRepository labRepository;

    public LabService(LabRepository labRepository) {
        this.labRepository = labRepository;
    }

    public PageResult<Lab> page(int page, int size, String keyword) {
        Specification<Lab> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(keyword)) {
                String like = "%" + keyword + "%";
                predicates.add(cb.or(
                        cb.like(root.get("labName"), like),
                        cb.like(root.get("location"), like)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<Lab> result = labRepository.findAll(spec,
                PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "id")));
        return new PageResult<>(result.getTotalElements(), result.getContent(), page, size);
    }

    public List<Lab> listAll() {
        return labRepository.findByEnabled(true);
    }

    public Lab getById(Long id) {
        return labRepository.findById(id)
                .orElseThrow(() -> new BusinessException("实验室不存在"));
    }

    public Lab create(LabRequest request) {
        Lab lab = new Lab();
        lab.setLabName(request.getLabName());
        lab.setLocation(request.getLocation());
        lab.setCapacity(request.getCapacity());
        lab.setDescription(request.getDescription());
        lab.setEnabled(request.getEnabled() == null ? true : request.getEnabled());
        return labRepository.save(lab);
    }

    public Lab update(Long id, LabRequest request) {
        Lab lab = getById(id);
        lab.setLabName(request.getLabName());
        lab.setLocation(request.getLocation());
        lab.setCapacity(request.getCapacity());
        lab.setDescription(request.getDescription());
        if (request.getEnabled() != null) {
            lab.setEnabled(request.getEnabled());
        }
        return labRepository.save(lab);
    }

    public void delete(Long id) {
        if (!labRepository.existsById(id)) {
            throw new BusinessException("实验室不存在");
        }
        labRepository.deleteById(id);
    }
}
