package com.example.MovieBookingApplication.Entity;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.Data;

@Entity
@Data
public class Movie {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private String name;
	private String description;
	private String genre;
	private Integer duration;
	private LocalDate releaseDate;
	private String language;

	// public long getId() {
	// 	return id;
	// }

	// public void setId(long id) {
	// 	this.id = id;
	// }

	// public String getName() {
	// 	return name;
	// }

	// public void setName(String name) {
	// 	this.name = name;
	// }

	// public String getDescription() {
	// 	return description;
	// }

	// public void setDescription(String description) {
	// 	this.description = description;
	// }

	// public String getGenre() {
	// 	return genre;
	// }

	// public void setGenre(String genre) {
	// 	this.genre = genre;
	// }

	// public Integer getDuration() {
	// 	return duration;
	// }

	// public void setDuration(Integer duration) {
	// 	this.duration = duration;
	// }

	// public LocalDate getReleaseDate() {
	// 	return releaseDate;
	// }

	// public void setReleaseDate(LocalDate releaseDate) {
	// 	this.releaseDate = releaseDate;
	// }

	// public String getLanguage() {
	// 	return language;
	// }

	// public void setLanguage(String language) {
	// 	this.language = language;
	// }

	// public List<Show> getShow() {
	// 	return show;
	// }

	// public void setShow(List<Show> show) {
	// 	this.show = show;
	// }

	@OneToMany(mappedBy ="movie", fetch = FetchType.LAZY)
	private List<Show> show;
	
}
