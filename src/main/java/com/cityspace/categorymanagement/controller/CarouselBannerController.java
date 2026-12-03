package com.cityspace.categorymanagement.controller;

import com.cityspace.categorymanagement.entity.CarouselBanner;
import com.cityspace.categorymanagement.service.CarouselBannerService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/carousels")
@CrossOrigin(origins = "*")
public class CarouselBannerController {

    private final CarouselBannerService service;

    public CarouselBannerController(CarouselBannerService service) {
        this.service = service;
    }

    // Add a banner to a carousel
    @PostMapping("/{carouselId}/banners/{bannerId}")
    public CarouselBanner addBannerToCarousel(
            @PathVariable Long carouselId,
            @PathVariable Long bannerId,
            @RequestParam(defaultValue = "0") Integer displayOrder) {

        return service.addBannerToCarousel(
                carouselId, bannerId, displayOrder);
    }

    // Get all banners assigned to a carousel
    @GetMapping("/{carouselId}/banners")
    public List<CarouselBanner> getBannersByCarousel(
            @PathVariable Long carouselId) {

        return service.getBannersByCarousel(carouselId);
    }

    // Remove one banner from a carousel
    @DeleteMapping("/{carouselId}/banners/{bannerId}")
    public void removeBannerFromCarousel(
            @PathVariable Long carouselId,
            @PathVariable Long bannerId) {

        service.removeBannerFromCarousel(carouselId, bannerId);
    }

    // Remove all banners from a carousel
    @DeleteMapping("/{carouselId}/banners")
    public void removeAllBannersFromCarousel(
            @PathVariable Long carouselId) {

        service.removeAllBannersFromCarousel(carouselId);
    }
}
