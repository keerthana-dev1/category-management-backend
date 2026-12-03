
package com.cityspace.categorymanagement.service;

import com.cityspace.categorymanagement.dto.BannerRequest;
import com.cityspace.categorymanagement.dto.BannerResponse;
import com.cityspace.categorymanagement.entity.Banner;
import com.cityspace.categorymanagement.repository.BannerRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BannerService {

    private final BannerRepository bannerRepository;

    public BannerService(BannerRepository bannerRepository) {
        this.bannerRepository = bannerRepository;
    }

    public BannerResponse createBanner(BannerRequest request) {

        Banner banner = new Banner();

        banner.setBannerCode(request.getBannerCode());
        banner.setTitle(request.getTitle());
        banner.setDescription(request.getDescription());
        banner.setImageUrl(request.getImageUrl());
        banner.setPlacement(request.getPlacement());
        banner.setChannel(request.getChannel());
        banner.setStartDate(request.getStartDate());
        banner.setEndDate(request.getEndDate());
        banner.setDisplayOrder(request.getDisplayOrder());
        banner.setStatus(request.getStatus());

        banner.setCreatedAt(LocalDateTime.now());
        banner.setUpdatedAt(LocalDateTime.now());

        Banner savedBanner = bannerRepository.save(banner);

        return mapToResponse(savedBanner);
    }

    public List<BannerResponse> getAllBanners() {

        return bannerRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public BannerResponse getBannerById(Long id) {

        Banner banner = bannerRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Banner not found with ID: " + id));

        return mapToResponse(banner);
    }

    public BannerResponse updateBanner(
            Long id, BannerRequest request) {

        Banner banner = bannerRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Banner not found with ID: " + id));

        banner.setBannerCode(request.getBannerCode());
        banner.setTitle(request.getTitle());
        banner.setDescription(request.getDescription());
        banner.setImageUrl(request.getImageUrl());
        banner.setPlacement(request.getPlacement());
        banner.setChannel(request.getChannel());
        banner.setStartDate(request.getStartDate());
        banner.setEndDate(request.getEndDate());
        banner.setDisplayOrder(request.getDisplayOrder());
        banner.setStatus(request.getStatus());

        banner.setUpdatedAt(LocalDateTime.now());

        Banner updatedBanner = bannerRepository.save(banner);

        return mapToResponse(updatedBanner);
    }

    public void deleteBanner(Long id) {

        Banner banner = bannerRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Banner not found with ID: " + id));

        bannerRepository.delete(banner);
    }

    private BannerResponse mapToResponse(Banner banner) {

        BannerResponse response = new BannerResponse();

        response.setId(banner.getId());
        response.setBannerCode(banner.getBannerCode());
        response.setTitle(banner.getTitle());
        response.setDescription(banner.getDescription());
        response.setImageUrl(banner.getImageUrl());
        response.setPlacement(banner.getPlacement());
        response.setChannel(banner.getChannel());
        response.setStartDate(banner.getStartDate());
        response.setEndDate(banner.getEndDate());
        response.setDisplayOrder(banner.getDisplayOrder());
        response.setStatus(banner.getStatus());
        response.setCreatedAt(banner.getCreatedAt());
        response.setUpdatedAt(banner.getUpdatedAt());

        return response;
    }
}
