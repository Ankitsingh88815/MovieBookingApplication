package com.example.MovieBookingApplication.DTO;

import java.time.LocalDateTime;
import java.util.List;

import com.example.MovieBookingApplication.Entity.Bookingstatus;

public class BookingDTO {

	private Integer numberOfSeats;
	private LocalDateTime bookingTime;
	private Double price;
	private Bookingstatus bookingstatus;
	private List<String> seatNumbers;
	private Long userId;
	private Long showId;
	
	public List<String> getSeatNumbers() {
		return seatNumbers;
	}
	public void setSeatNumbers(List<String> seatNumbers) {
		this.seatNumbers = seatNumbers;
	}
	public Long getUserId() {
		return userId;
	}
	public void setUserId(Long userId) {
		this.userId = userId;
	}
	public Long getShowId() {
		return showId;
	}
	public void setShowId(Long showId) {
		this.showId = showId;
	}
	public Integer getNumberOfSeats() {
		return numberOfSeats;
	}
	public void setNumberOfSeats(Integer numberOfSeats) {
		this.numberOfSeats = numberOfSeats;
	}
	public LocalDateTime getBookingTime() {
		return bookingTime;
	}
	public void setBookingTime(LocalDateTime bookingTime) {
		this.bookingTime = bookingTime;
	}
	public Double getPrice() {
		return price;
	}
	public void setPrice(Double price) {
		this.price = price;
	}
	public Bookingstatus getBookingstatus() {
		return bookingstatus;
	}
	public void setBookingstatus(Bookingstatus bookingstatus) {
		this.bookingstatus = bookingstatus;
	}
	
	
	
	
}
