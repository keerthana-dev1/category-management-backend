package com.cityspace.categorymanagement.repository;

import com.cityspace.categorymanagement.entity.CarouselBanner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarouselBannerRepository
        extends JpaRepository<CarouselBanner, Long> {

    List<CarouselBanner> findByCarouselId(Long carouselId);

    List<CarouselBanner> findByBannerId(Long bannerId);

    List<CarouselBanner> findByCarouselIdOrderByDisplayOrderAsc(
            Long carouselId
    );

    void deleteByCarouselId(Long carouselId);

}
