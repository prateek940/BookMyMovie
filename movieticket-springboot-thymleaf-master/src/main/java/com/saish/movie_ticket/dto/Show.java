package com.saish.movie_ticket.dto;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "movie_show")
public class Show {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;

	// 1 = 10AM
	// 2 = 1PM
	// 3 = 4PM
	// 4 = 7PM
	// 5 = 10PM
	private int timing;

	private boolean available = false;

	private double ticketPrice;

	// IMPORTANT NEW FIELD
	private LocalDate showDate;

	@ManyToOne
	private Movie movie;

	@ManyToOne
	private Screen screen;
}