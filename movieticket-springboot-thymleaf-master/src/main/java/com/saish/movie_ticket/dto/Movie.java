package com.saish.movie_ticket.dto;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Data
@Entity
public class Movie {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;

	private String name;

	private String language;

	private String genre;

	private String description;

	private int duration;

	private String cast;

	private String moviePoster;

	private String trailerLink;

	private LocalDate releaseDate;

	private double price;

	private String imageLink;

}