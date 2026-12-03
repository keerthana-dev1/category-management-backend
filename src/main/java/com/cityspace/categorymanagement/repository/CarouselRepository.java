package com.cityspace.categorymanagement.repository;

import com.cityspace.categorymanagement.entity.Carousel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarouselRepository extends JpaRepository<Carousel, Long> {

    List<Carousel> findByIsActive(Boolean isActive);

    List<Carousel> findByPlacement(String placement);

    List<Carousel> findByChannel(String channel);

}
