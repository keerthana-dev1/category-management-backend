package com.cityspace.categorymanagement.repository;

import com.cityspace.categorymanagement.entity.Banner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BannerRepository extends JpaRepository<Banner, Long> {

    Optional<Banner> findByBannerCode(String bannerCode);

    List<Banner> findByStatus(String status);

    List<Banner> findByPlacement(String placement);

    List<Banner> findByChannel(String channel);

}
