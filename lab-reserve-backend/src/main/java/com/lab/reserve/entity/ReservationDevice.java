package com.lab.reserve.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "biz_reservation_device")
public class ReservationDevice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reservation_id", nullable = false)
    private Long reservationId;

    @Column(name = "device_id", nullable = false)
    private Long deviceId;
}
