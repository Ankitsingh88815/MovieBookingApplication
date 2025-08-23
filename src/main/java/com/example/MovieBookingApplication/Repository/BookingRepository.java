package com.example.MovieBookingApplication.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.MovieBookingApplication.Entity.Booking;
import com.example.MovieBookingApplication.Entity.Bookingstatus;
import com.example.MovieBookingApplication.Entity.Show;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long>{

	List<Booking> findByUserId(Long id);
	List<Booking> findByStatus(Bookingstatus status);
	List<Booking> findByShowId(Long showId);

	@Query("SELECT b.show FROM Booking b WHERE b.id = :bookingId")
    Show findShowByBookingId(@Param("bookingId") Long bookingId);

}
