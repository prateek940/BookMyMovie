package com.saish.movie_ticket.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.saish.movie_ticket.dto.Movie;
import com.saish.movie_ticket.repository.MovieRepository;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Value("${admin.email}")
    private String adminEmail;

    @Value("${admin.password}")
    private String adminPassword;

    @Autowired
    MovieRepository movieRepository;

    @GetMapping("/login")
    public String loadLogin() {
        return "admin-login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpSession session) {

        if (email.equals(adminEmail)
                && password.equals(adminPassword)) {

            session.setAttribute("admin", "admin");

            return "redirect:/admin/home";
        }

        session.setAttribute("failure", "Invalid Email or Password");

        return "redirect:/admin/login";
    }

    @GetMapping("/home")
    public String home(HttpSession session) {

        if (session.getAttribute("admin") != null) {
            return "admin-home";
        }

        return "redirect:/admin/login";
    }

    @GetMapping("/add-movie")
    public String loadAddMovie(HttpSession session) {

        if (session.getAttribute("admin") != null) {

            return "add-movie";
        }

        session.setAttribute("failure", "Login First");

        return "redirect:/admin/login";
    }

    @PostMapping("/add-movie")
    public String addMovie(Movie movie,
                           HttpSession session) {

        if (session.getAttribute("admin") != null) {

            movieRepository.save(movie);

            session.setAttribute("success",
                    "Movie Added Successfully");

            return "redirect:/admin/home";
        }

        session.setAttribute("failure", "Login First");

        return "redirect:/admin/login";
    }
}