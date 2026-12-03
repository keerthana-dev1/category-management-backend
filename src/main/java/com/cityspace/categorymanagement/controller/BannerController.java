package com.cityspace.categorymanagement.controller;

import com.cityspace.categorymanagement.dto.BannerRequest;
import com.cityspace.categorymanagement.dto.BannerResponse;
import com.cityspace.categorymanagement.service.BannerService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/banners")
@CrossOrigin(origins = "*")
public class BannerController {

    private final BannerService service;

    public BannerController(BannerService service) {
        this.service = service;
    }

    @PostMapping
    public BannerResponse createBanner(@RequestBody BannerRequest request) {
        return service.createBanner(request);
    }

    @GetMapping
    public List<BannerResponse> getAllBanners() {
        return service.getAllBanners();
    }

    @GetMapping("/{id}")
    public BannerResponse getBannerById(@PathVariable Long id) {
        return service.getBannerById(id);
    }

    @PutMapping("/{id}")
    public BannerResponse updateBanner(
            @PathVariable Long id,
            @RequestBody BannerRequest request) {
        return service.updateBanner(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteBanner(@PathVariable Long id) {
        service.deleteBanner(id);
    }
}