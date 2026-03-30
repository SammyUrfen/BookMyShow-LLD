package com.bookmyshow.service;

import com.bookmyshow.enums.SeatStatus;
import com.bookmyshow.exception.ShowNotFoundException;
import com.bookmyshow.model.City;
import com.bookmyshow.model.Movie;
import com.bookmyshow.model.Screen;
import com.bookmyshow.model.Seat;
import com.bookmyshow.model.Show;
import com.bookmyshow.model.Theater;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ShowService {
    private final List<Show> allShows;
    private final List<Movie> allMovies;
    private final List<Theater> allTheaters;

    public ShowService() {
        this.allShows = new ArrayList<Show>();
        this.allMovies = new ArrayList<Movie>();
        this.allTheaters = new ArrayList<Theater>();
    }

    public void addMovie(Movie movie) {
        allMovies.add(movie);
        System.out.println("Movie added: " + movie.getTitle() + ".");
    }

    public void addTheater(Theater theater) {
        allTheaters.add(theater);
        System.out.println("Theater added: " + theater.getName() + ".");
    }

    public Show scheduleShow(Movie movie, Screen screen, LocalDateTime startTime) {
        String showId = UUID.randomUUID().toString();
        Show show = new Show(showId, movie, screen, startTime);
        allShows.add(show);
        System.out.println("Show scheduled: " + movie.getTitle() + " at " + startTime + ".");
        return show;
    }

    public List<Show> getShowsForMovieInCity(Movie movie, City city) {
        List<Show> matchingShows = new ArrayList<Show>();
        for (int index = 0; index < allShows.size(); index++) {
            Show show = allShows.get(index);
            boolean isMovieMatch = show.getMovie().getId().equals(movie.getId());
            boolean isCityMatch = show.getScreen().getTheater().getCity().getId().equals(city.getId());
            if (isMovieMatch && isCityMatch) {
                matchingShows.add(show);
            }
        }
        return matchingShows;
    }

    public List<Seat> getAvailableSeatsForShow(Show show) {
        List<Seat> availableSeats = new ArrayList<Seat>();
        List<Seat> seats = show.getScreen().getSeats();
        for (int index = 0; index < seats.size(); index++) {
            Seat seat = seats.get(index);
            SeatStatus seatStatus = show.getSeatStatus(seat.getId());
            if (seatStatus == SeatStatus.AVAILABLE) {
                availableSeats.add(seat);
            }
        }
        return availableSeats;
    }

    public Show findShowById(String id) {
        for (int index = 0; index < allShows.size(); index++) {
            Show show = allShows.get(index);
            if (show.getId().equals(id)) {
                return show;
            }
        }
        throw new ShowNotFoundException("Show not found with id: " + id);
    }
}

