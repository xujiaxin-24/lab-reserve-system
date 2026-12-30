package com.lab.reserve.repository;

import com.lab.reserve.entity.ReservationDevice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservationDeviceRepository extends JpaRepository<ReservationDevice, Long> {
    List<ReservationDevice> findByReservationId(Long reservationId);
    void deleteByReservationId(Long reservationId);
}
