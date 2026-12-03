
package com.cityspace.categorymanagement.service;

import com.cityspace.categorymanagement.entity.Banner;
import com.cityspace.categorymanagement.entity.Carousel;
import com.cityspace.categorymanagement.entity.CarouselBanner;
import com.cityspace.categorymanagement.repository.BannerRepository;
import com.cityspace.categorymanagement.repository.CarouselBannerRepository;
import com.cityspace.categorymanagement.repository.CarouselRepository;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CarouselBannerService {

    private final CarouselBannerRepository carouselBannerRepository;
    private final CarouselRepository carouselRepository;
    private final BannerRepository bannerRepository;

    public CarouselBannerService(
            CarouselBannerRepository carouselBannerRepository,
            CarouselRepository carouselRepository,
            BannerRepository bannerRepository) {

        this.carouselBannerRepository = carouselBannerRepository;
        this.carouselRepository = carouselRepository;
        this.bannerRepository = bannerRepository;
    }

    @Transactional
    public CarouselBanner addBannerToCarousel(
            Long carouselId,
            Long bannerId,
            Integer displayOrder) {

        Carousel carousel = carouselRepository.findById(carouselId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Carousel not found: " + carouselId));

        Banner banner = bannerRepository.findById(bannerId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Banner not found: " + bannerId));

        boolean alreadyExists = carouselBannerRepository
                .findByCarouselId(carouselId)
                .stream()
                .anyMatch(item ->
                        item.getBanner().getId().equals(bannerId));

        if (alreadyExists) {
            throw new IllegalArgumentException(
                    "This banner is already assigned to the carousel");
        }

        CarouselBanner carouselBanner = new CarouselBanner();
        carouselBanner.setCarousel(carousel);
        carouselBanner.setBanner(banner);
        carouselBanner.setDisplayOrder(displayOrder);

        return carouselBannerRepository.save(carouselBanner);
    }

    public List<CarouselBanner> getBannersByCarousel(Long carouselId) {

        if (!carouselRepository.existsById(carouselId)) {
            throw new EntityNotFoundException("Carousel not found: " + carouselId);
        }

        return carouselBannerRepository
                .findByCarouselIdOrderByDisplayOrderAsc(carouselId);
    }

    @Transactional
    public void removeBannerFromCarousel(Long carouselId, Long bannerId) {

        List<CarouselBanner> items =
                carouselBannerRepository.findByCarouselId(carouselId);

        CarouselBanner matchingItem = items.stream()
                .filter(item ->
                        item.getBanner().getId().equals(bannerId))
                .findFirst()
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Banner assignment not found"));

        carouselBannerRepository.delete(matchingItem);
    }

    @Transactional
    public void removeAllBannersFromCarousel(Long carouselId) {

        if (!carouselRepository.existsById(carouselId)) {
            throw new EntityNotFoundException("Carousel not found: " + carouselId);
        }

        carouselBannerRepository.deleteByCarouselId(carouselId);
    }
}
