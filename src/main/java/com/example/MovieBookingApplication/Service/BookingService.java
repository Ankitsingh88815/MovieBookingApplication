package com.example.MovieBookingApplication.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.MovieBookingApplication.DTO.BookingDTO;
import com.example.MovieBookingApplication.Entity.Booking;
import com.example.MovieBookingApplication.Entity.Bookingstatus;
import com.example.MovieBookingApplication.Entity.Show;
import com.example.MovieBookingApplication.Entity.User;
import com.example.MovieBookingApplication.Repository.BookingRepository;
import com.example.MovieBookingApplication.Repository.ShowRepository;
import com.example.MovieBookingApplication.Repository.UserRepository;

@Service
public class BookingService {
	
	@Autowired
	private BookingRepository bookingRepository;
	
	@Autowired
	private ShowRepository showRepository;
	
	@Autowired
	private UserRepository userRepository;
	
	public Booking createBooking(BookingDTO bookingDTO) {
		
		// Show show = (Show)showRepository.findById(null)
		// 		.orElseThrow(()-> new RuntimeException("Show not found"));
		Show show = showRepository.findById(bookingDTO.getShowId())
        						.orElseThrow(() -> new RuntimeException("Show not found"));
		if(!isSeatAvailable(show.getId(), bookingDTO.getNumberOfSeats())) {
			throw new RuntimeException("Not enough seat are available");
		}
		if(bookingDTO.getSeatNumbers().size()!=bookingDTO.getNumberOfSeats()) {
			throw new RuntimeException("seeat number and seat must be equal");
		}
		validateDuplicateSeat(show.getId(),bookingDTO.getSeatNumbers());
		
		User user = userRepository.findById(bookingDTO.getUserId())
				.orElseThrow(()-> new RuntimeException("User not found"));
		
				Booking booking = new Booking();
				booking.setUser(user);
				booking.setShow(show);
				booking.setSeatNumbers(bookingDTO.getSeatNumbers());
				booking.setNumberOfSeats(bookingDTO.getNumberOfSeats());
				booking.setPrice(calculateTotalAmount(show.getPrice(),bookingDTO.getNumberOfSeats()));
				booking.setBookingTime(LocalDateTime.now());
				booking.setStatus(Bookingstatus.PENDING);

				return bookingRepository.save(booking);
	}
	
	public double calculateTotalAmount(Double price , Integer numberOfSeats) {
		return price*numberOfSeats;
	}
	
	public boolean isSeatAvailable(Long showid, Integer numberOfSeats) {
	Show show = showRepository.findById(showid)
			.orElseThrow(()-> new RuntimeException("There is no any show for this id"));
	
	int bookedSeat = show.getBookings()                 // Get all bookings for the show
		    .stream()                                       // Convert to Stream
		    .filter(booking -> booking.getStatus()   // Keep only bookings where
		                    != Bookingstatus.CANCELLED)     // status is not CANCELLED
		    .mapToInt(Booking::getNumberOfSeats)            // Extract seat count as int
		    .sum();                                         // Sum all seat counts

	
	return (show.getTheater().getTheaterCapacity()-bookedSeat)>=numberOfSeats;
	}
	
	public void validateDuplicateSeat(Long showId, List<String> seatNumber) {
		Show show = showRepository.findById(showId)
				.orElseThrow(()-> new RuntimeException("show not found"));
		
		Set<String> occupiedSeats = show.getBookings().stream()
				.filter(b -> b.getStatus()!= Bookingstatus.CANCELLED)
				.flatMap(b->b.getSeatNumbers().stream())
				.collect(Collectors.toSet());
		
		List<String> duplicateSeats = seatNumber.stream()
				.filter(occupiedSeats::contains)
				.collect(Collectors.toList());
		if(!duplicateSeats.isEmpty()) {
			throw new RuntimeException("Seats are already booked");
		}
	}
	
	public List<Booking> getUserBookings(Long id){
		return bookingRepository.findByUserId(id);
	
	}
	
	public List<Booking> getShowBookings(Long id){
		return bookingRepository.findByShowId(id);
		
	}
	
	public Booking confirmBooking(Long id) {
		
		Booking booking = bookingRepository.findById(id)
				.orElseThrow(()-> new RuntimeException("No booking is found for this id "+id));
		
		// Payment process
		
		if (booking.getStatus()!=Bookingstatus.PENDING) {
			throw new RuntimeException("Booking is not in Pending");
		}
		
		booking.setStatus(Bookingstatus.CONFIRM);
		return bookingRepository.save(booking);
		
	}
	
	public Booking cancelBooking(Long id) {
		Booking booking = bookingRepository.findById(id)
				.orElseThrow(()-> new RuntimeException("No booking is found for this id "+id));
		
		validateCancellation(booking);
		booking.setStatus(Bookingstatus.CANCELLED);
		return bookingRepository.save(booking);
	}
	
	public void validateCancellation(Booking booking) {
		LocalDateTime showTime = booking.getShow().getShowTime();
		LocalDateTime deadlineTime = showTime.minusHours(2);
		
		if(LocalDateTime.now().isAfter(deadlineTime)) {
			throw new RuntimeException("Cannot calcel the booking");
		}
		if(booking.getStatus()==Bookingstatus.CANCELLED) {
			throw new RuntimeException("Booking already been canceled");
		}
	}
	
	public List<Booking> getBookingsByStatus(Bookingstatus bookingstatus) {
		return bookingRepository.findByStatus(bookingstatus);
	}
	
	

}
