
package com.cityspace.categorymanagement.service;

import com.cityspace.categorymanagement.dto.CarouselRequest;
import com.cityspace.categorymanagement.dto.CarouselResponse;
import com.cityspace.categorymanagement.entity.Carousel;
import com.cityspace.categorymanagement.repository.CarouselRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CarouselService {

    private final CarouselRepository carouselRepository;

    public CarouselService(CarouselRepository carouselRepository) {
        this.carouselRepository = carouselRepository;
    }

    // Create Carousel
    public CarouselResponse createCarousel(CarouselRequest request) {

        Carousel carousel = new Carousel();

        carousel.setCarouselName(request.getCarouselName());
        carousel.setPlacement(request.getPlacement());
        carousel.setChannel(request.getChannel());
        carousel.setIsActive(
                request.getIsActive() != null
                        ? request.getIsActive()
                        : true
        );

        carousel.setCreatedAt(LocalDateTime.now());
        carousel.setUpdatedAt(LocalDateTime.now());

        Carousel savedCarousel = carouselRepository.save(carousel);

        return mapToResponse(savedCarousel);
    }

    // Get All Carousels
    public List<CarouselResponse> getAllCarousels() {

        return carouselRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Carousel By ID
    public CarouselResponse getCarouselById(Long id) {

        Carousel carousel = carouselRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Carousel not found with ID: " + id));

        return mapToResponse(carousel);
    }

    // Update Carousel
    public CarouselResponse updateCarousel(Long id, CarouselRequest request) {

        Carousel carousel = carouselRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Carousel not found with ID: " + id));

        carousel.setCarouselName(request.getCarouselName());
        carousel.setPlacement(request.getPlacement());
        carousel.setChannel(request.getChannel());

        if (request.getIsActive() != null) {
            carousel.setIsActive(request.getIsActive());
        }

        carousel.setUpdatedAt(LocalDateTime.now());

        Carousel updatedCarousel = carouselRepository.save(carousel);

        return mapToResponse(updatedCarousel);
    }

    // Delete Carousel
    public void deleteCarousel(Long id) {

        Carousel carousel = carouselRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Carousel not found with ID: " + id));

        carouselRepository.delete(carousel);
    }

    // Convert Entity to Response DTO
    private CarouselResponse mapToResponse(Carousel carousel) {

        CarouselResponse response = new CarouselResponse();

        response.setId(carousel.getId());
        response.setCarouselName(carousel.getCarouselName());
        response.setPlacement(carousel.getPlacement());
        response.setChannel(carousel.getChannel());
        response.setIsActive(carousel.getIsActive());
        response.setCreatedAt(carousel.getCreatedAt());
        response.setUpdatedAt(carousel.getUpdatedAt());

        return response;
    }
}
