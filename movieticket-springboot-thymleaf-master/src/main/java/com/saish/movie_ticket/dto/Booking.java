package com.saish.movie_ticket.dto;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Entity
@Data
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private double price;

    private boolean booked = false;

    private String paymentId;

    private LocalDateTime bookingTime;

    @ManyToOne
    private Customer customer;

    @ManyToOne
    private Show show;

    @ManyToMany(fetch = FetchType.EAGER)
    private List<Seat> seatNumbers;

}