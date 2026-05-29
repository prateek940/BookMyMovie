package com.saish.movie_ticket.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.saish.movie_ticket.dto.Movie;
import com.saish.movie_ticket.dto.Screen;
import com.saish.movie_ticket.dto.Seat;
import com.saish.movie_ticket.dto.Show;
import com.saish.movie_ticket.dto.Theatre;
import com.saish.movie_ticket.helper.AES;
import com.saish.movie_ticket.helper.EmailSendingHelper;
import com.saish.movie_ticket.repository.CustomerRepository;
import com.saish.movie_ticket.repository.MovieRepository;
import com.saish.movie_ticket.repository.ScreenRepository;
import com.saish.movie_ticket.repository.ShowRepository;
import com.saish.movie_ticket.repository.TheatreRepository;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/theatre")
public class TheaterController {

	@Autowired
	Theatre theatre;

	@Autowired
	CustomerRepository customerRepository;

	@Autowired
	TheatreRepository theatreRepository;

	@Autowired
	MovieRepository movieRepository;

	@Autowired
	EmailSendingHelper emailSendingHelper;

	@Autowired
	ShowRepository showRepository;

	@Autowired
	ScreenRepository screenRepository;

	@GetMapping("/signup")
	public String loadSignup(ModelMap map) {

		map.put("theatre", theatre);

		return "theatre-signup.html";
	}

	@PostMapping("/signup")
	public String signup(@Valid Theatre theatre,
	                     BindingResult result,
	                     HttpSession session) {

		if (!theatre.getPassword().equals(theatre.getConfirmPassword())) {

			result.rejectValue(
					"confirmPassword",
					"error.confirmPassword",
					"* Password Missmatch");
		}

		if (customerRepository.existsByEmail(theatre.getEmail())
				|| theatreRepository.existsByEmail(theatre.getEmail())) {

			result.rejectValue(
					"email",
					"error.email",
					"* Account Already Exists");
		}

		if (customerRepository.existsByMobile(theatre.getMobile())
				|| theatreRepository.existsByMobile(theatre.getMobile())) {

			result.rejectValue(
					"mobile",
					"error.mobile",
					"* Account Already Exists");
		}

		if (result.hasErrors()) {

			return "theatre-signup.html";

		}  else {

		theatre.setPassword(AES.encrypt(theatre.getPassword(), "123"));

		theatre.setOtp(new Random().nextInt(100000, 1000000));

		System.out.println("OTP -> " + theatre.getOtp());

		emailSendingHelper.sendMailToTheatre(theatre);

		theatreRepository.save(theatre);

		session.setAttribute("success", "Otp Sent Success!!!");

		session.setAttribute("id", theatre.getId());

		return "redirect:/theatre/enter-otp";
	}
	}

	@GetMapping("/resend-otp/{id}")
	public String resendOtp(@PathVariable int id,
	                        HttpSession session) {

		Theatre theatre =
				theatreRepository.findById(id).orElseThrow();

		theatre.setOtp(
				new Random().nextInt(100000, 1000000));

		theatreRepository.save(theatre);

		session.setAttribute(
				"success",
				"OTP Resent Successfully");

		session.setAttribute(
				"id",
				theatre.getId());

		return "redirect:/theatre/enter-otp";
	}

	@GetMapping("/enter-otp")
	public String enterOtp(ModelMap map) {

		map.put("user", "theatre");

		return "enter-otp.html";
	}

	@PostMapping("/verify-otp")
	public String verifyOtp(@RequestParam int id,
	                        @RequestParam int otp,
	                        HttpSession session) {

		Theatre theatre = theatreRepository.findById(id).orElseThrow();

		if (theatre.getOtp() == otp) {

			theatre.setVerified(true);

			theatreRepository.save(theatre);

			session.setAttribute("success", "Account Created Success");

			return "redirect:/login";

		} else {

			session.setAttribute("failure", "Invalid OTP! Try Again");

			return "redirect:/theatre/enter-otp";
		}
	}

	@GetMapping("/add-screen")
	public String addScreen(HttpSession session) {

		if (session.getAttribute("theatre") != null) {

			return "add-screen.html";

		} else {

			session.setAttribute(
					"failure",
					"Invalid Session, Login Again");

			return "redirect:/login";
		}
	}

	@PostMapping("/add-screen")
	public String addScreen(Screen screen,
	                        HttpSession session) {

		Theatre theatre =
				(Theatre) session.getAttribute("theatre");

		if (theatre != null) {

			boolean flag = false;

			List<Screen> screens = theatre.getScreens();

			for (Screen screen1 : screens) {

				if (screen.getName()
						.equalsIgnoreCase(screen1.getName())) {

					flag = true;

					break;
				}
			}

			if (flag) {

				session.setAttribute(
						"failure",
						"Screen Already Exists");

				return "redirect:/";

			} else {

				List<Seat> seats = new ArrayList<>();

				for (char i = 'A';
				     i < 'A' + screen.getRow();
				     i++) {

					for (int j = 1;
					     j <= screen.getColumn();
					     j++) {

						Seat seat = new Seat();

						seat.setSeatNumber(i + "" + j);

						seat.setOccupied(false);

						seats.add(seat);
					}
				}

				screen.setSeats(seats);

				screens.add(screen);

				screen.setTheatre(theatre);

				theatreRepository.save(theatre);

				session.setAttribute(
						"theatre",
						theatreRepository.findById(theatre.getId())
								.orElseThrow());

				session.setAttribute(
						"success",
						"Screen and Seats Added Success");

				return "redirect:/";
			}

		} else {

			session.setAttribute(
					"failure",
					"Invalid Session, Login Again");

			return "redirect:/login";
		}
	}

	@GetMapping("/manage-movie")
	public String manageMovie(HttpSession session,
	                          ModelMap map) {

		Theatre theatre =
				(Theatre) session.getAttribute("theatre");

		if (theatre != null) {

			map.put("movies", movieRepository.findAll());

			return "manage-movie.html";

		} else {

			session.setAttribute(
					"failure",
					"Invalid Session, Login Again");

			return "redirect:/login";
		}
	}

	@GetMapping("/add-show")
	public String addShow(HttpSession session,
	                      ModelMap map) {

		Theatre theatre =
				(Theatre) session.getAttribute("theatre");

		if (theatre != null) {

			List<Screen> screens = theatre.getScreens();

			List<Movie> movies = movieRepository.findAll();

			if (screens.isEmpty()) {

				session.setAttribute(
						"failure",
						"No Screens Available");

				return "redirect:/";
			}

			if (movies.isEmpty()) {

				session.setAttribute(
						"failure",
						"No Movies Available");

				return "redirect:/";
			}

			map.put("screens", screens);

			map.put("movies", movies);

			return "add-show.html";

		} else {

			session.setAttribute(
					"failure",
					"Invalid Session, Login Again");

			return "redirect:/login";
		}
	}

	@PostMapping("/add-show")
	public String saveShow(
			@RequestParam int movieId,
			@RequestParam int screenId,
			@RequestParam int timing,
			@RequestParam double ticketPrice,
			@RequestParam String showDate,
			HttpSession session) {

		Theatre theatre =
				(Theatre) session.getAttribute("theatre");

		if (theatre != null) {

			Movie movie =
					movieRepository.findById(movieId)
							.orElseThrow();

			Screen screen =
					screenRepository.findById(screenId)
							.orElseThrow();

			java.time.LocalDate parsedDate =
					java.time.LocalDate.parse(showDate);

			boolean alreadyExists =
					showRepository
							.existsByScreenAndTimingAndShowDateAndAvailableTrue(
									screen,
									timing,
									parsedDate);

			if (alreadyExists) {

				session.setAttribute(
						"failure",
						"Show already exists for this screen, timing and date");

				return "redirect:/theatre/add-show";
			}

			Show show = new Show();

			show.setMovie(movie);

			show.setScreen(screen);

			show.setTiming(timing);

			show.setTicketPrice(ticketPrice);

			show.setShowDate(parsedDate);

			show.setAvailable(true);

			showRepository.save(show);

			session.setAttribute(
					"success",
					"Show Added Successfully");

			return "redirect:/theatre/view-shows";

		} else {

			session.setAttribute(
					"failure",
					"Invalid Session, Login Again");

			return "redirect:/login";
		}
	}

	@GetMapping("/view-shows")
	public String viewShows(HttpSession session,
	                        ModelMap map) {

		Theatre theatre =
				(Theatre) session.getAttribute("theatre");

		if (theatre != null) {

			List<Show> shows = showRepository.findAll();

			map.put("shows", shows);

			return "view-shows.html";

		} else {

			session.setAttribute(
					"failure",
					"Invalid Session");

			return "redirect:/login";
		}
	}

	@GetMapping("/delete-show/{id}")
	public String deleteShow(@PathVariable int id,
	                         HttpSession session) {

		Theatre theatre =
				(Theatre) session.getAttribute("theatre");

		if (theatre != null) {

			showRepository.deleteById(id);

			session.setAttribute(
					"success",
					"Show Deleted Successfully");

			return "redirect:/theatre/view-shows";

		} else {

			session.setAttribute(
					"failure",
					"Invalid Session");

			return "redirect:/login";
		}
	}

	@GetMapping("/add-movie")
	public String loadAddMovie(HttpSession session) {

		Theatre theatre =
				(Theatre) session.getAttribute("theatre");

		if (theatre != null) {

			return "add-movie.html";

		} else {

			session.setAttribute(
					"failure",
					"Invalid Session, Login Again");

			return "redirect:/login";
		}
	}

	@PostMapping("/add-movie")
	public String addMovie(
			Movie movie,
			HttpSession session) {

		Theatre theatre =
				(Theatre) session.getAttribute("theatre");

		if (theatre != null) {

			movieRepository.save(movie);

			session.setAttribute(
					"success",
					"Movie Added Successfully");

			return "redirect:/theatre/manage-movie";

		} else {

			session.setAttribute(
					"failure",
					"Invalid Session, Login Again");

			return "redirect:/login";
		}
	}

	@GetMapping("/manage-show")
	public String manageShow(HttpSession session,
	                         ModelMap map) {

		Theatre theatre =
				(Theatre) session.getAttribute("theatre");

		if (theatre != null) {

			List<Show> shows = showRepository.findAll();

			map.put("shows", shows);

			return "manage-show.html";

		} else {

			session.setAttribute(
					"failure",
					"Invalid Session");

			return "redirect:/login";
		}
	}

	@GetMapping("/manage-screen")
	public String manageScreen(HttpSession session,
	                           ModelMap map) {

		Theatre theatre =
				(Theatre) session.getAttribute("theatre");

		if (theatre != null) {

			map.put("screens", theatre.getScreens());

			return "manage-screen.html";

		} else {

			session.setAttribute(
					"failure",
					"Invalid Session");

			return "redirect:/login";
		}
	}

	@GetMapping("/open-booking/{id}")
	public String openBooking(@PathVariable int id,
	                          HttpSession session) {

		Theatre theatre =
				(Theatre) session.getAttribute("theatre");

		if (theatre != null) {

			Show show = showRepository.findById(id).orElseThrow();

			show.setAvailable(true);

			showRepository.save(show);

			session.setAttribute(
					"success",
					"Booking Opened Successfully");

			return "redirect:/theatre/manage-show";

		} else {

			session.setAttribute(
					"failure",
					"Invalid Session");

			return "redirect:/login";
		}
	}

	@GetMapping("/close-booking/{id}")
	public String closeBooking(@PathVariable int id,
	                           HttpSession session) {

		Theatre theatre =
				(Theatre) session.getAttribute("theatre");

		if (theatre != null) {

			Show show = showRepository.findById(id).orElseThrow();

			show.setAvailable(false);

			showRepository.save(show);

			session.setAttribute(
					"success",
					"Booking Closed Successfully");

			return "redirect:/theatre/manage-show";

		} else {

			session.setAttribute(
					"failure",
					"Invalid Session");

			return "redirect:/login";
		}
	}
}