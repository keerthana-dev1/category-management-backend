package com.cityspace.categorymanagement.controller;

import com.cityspace.categorymanagement.dto.CarouselRequest;
import com.cityspace.categorymanagement.dto.CarouselResponse;
import com.cityspace.categorymanagement.service.CarouselService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/carousels")
@CrossOrigin(origins = "*")
public class CarouselController {

    private final CarouselService service;

    public CarouselController(CarouselService service) {
        this.service = service;
    }

    @PostMapping
    public CarouselResponse createCarousel(@RequestBody CarouselRequest request) {
        return service.createCarousel(request);
    }

    @GetMapping
    public List<CarouselResponse> getAllCarousels() {
        return service.getAllCarousels();
    }

    @GetMapping("/{id}")
    public CarouselResponse getCarouselById(@PathVariable Long id) {
        return service.getCarouselById(id);
    }

    @PutMapping("/{id}")
    public CarouselResponse updateCarousel(
            @PathVariable Long id,
            @RequestBody CarouselRequest request) {
        return service.updateCarousel(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteCarousel(@PathVariable Long id) {
        service.deleteCarousel(id);
    }
}