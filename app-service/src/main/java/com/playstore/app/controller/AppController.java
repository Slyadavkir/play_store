package com.playstore.app.controller;

import com.playstore.app.dto.AppDto;
import com.playstore.app.service.AppService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/apps")
public class AppController {

    private final AppService appService;

    @Autowired
    public AppController(AppService appService) {
        this.appService = appService;
    }

    @PostMapping
    public ResponseEntity<AppDto> createApp(@RequestBody AppDto appDto,
                                            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader) {
        if (userIdHeader != null) {
            appDto.setOwnerId(Long.parseLong(userIdHeader));
        }
        return new ResponseEntity<>(appService.createApp(appDto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AppDto> updateApp(@PathVariable("id") Long appId,
                                            @RequestBody AppDto appDto,
                                            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader) {
        AppDto existingApp = appService.getAppById(appId);
        if (userIdHeader != null && !existingApp.getOwnerId().equals(Long.parseLong(userIdHeader))) {
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
        return ResponseEntity.ok(appService.updateApp(appId, appDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteApp(@PathVariable("id") Long appId,
                                            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader) {
        AppDto existingApp = appService.getAppById(appId);
        if (userIdHeader != null && !existingApp.getOwnerId().equals(Long.parseLong(userIdHeader))) {
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
        appService.deleteApp(appId);
        return ResponseEntity.ok("Application deleted successfully.");
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppDto> getAppById(@PathVariable("id") Long appId) {
        return ResponseEntity.ok(appService.getAppById(appId));
    }

    @GetMapping
    public ResponseEntity<Page<AppDto>> getAllApps(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sortBy", defaultValue = "id") String sortBy,
            @RequestParam(value = "direction", defaultValue = "asc") String direction) {
        
        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(appService.getAllApps(pageable));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<AppDto>> searchApps(
            @RequestParam("name") String name,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(appService.searchAppsByName(name, pageable));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<Page<AppDto>> filterByCategory(
            @PathVariable("category") String category,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(appService.filterAppsByCategory(category, pageable));
    }

    @GetMapping("/rating/{rating}")
    public ResponseEntity<Page<AppDto>> filterByRating(
            @PathVariable("rating") Double rating,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(appService.filterAppsByRating(rating, pageable));
    }

    @GetMapping("/owner")
    public ResponseEntity<List<AppDto>> getAppsByOwner(@RequestHeader(value = "X-User-Id") Long ownerId) {
        return ResponseEntity.ok(appService.getAppsByOwner(ownerId));
    }

    @PutMapping("/{id}/visibility")
    public ResponseEntity<AppDto> changeVisibility(@PathVariable("id") Long appId,
                                                    @RequestParam("visible") Boolean visible,
                                                    @RequestHeader(value = "X-User-Id", required = false) String userIdHeader) {
        AppDto existingApp = appService.getAppById(appId);
        if (userIdHeader != null && !existingApp.getOwnerId().equals(Long.parseLong(userIdHeader))) {
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
        return ResponseEntity.ok(appService.changeVisibility(appId, visible));
    }

    @PostMapping("/{id}/download")
    public ResponseEntity<AppDto> downloadApp(@PathVariable("id") Long appId) {
        return ResponseEntity.ok(appService.incrementDownloads(appId));
    }

    @PutMapping("/{id}/rating")
    public ResponseEntity<AppDto> updateRating(@PathVariable("id") Long appId, @RequestParam("rating") Double rating) {
        return ResponseEntity.ok(appService.updateAppRating(appId, rating));
    }

    @GetMapping("/trending")
    public ResponseEntity<List<AppDto>> getTrending() {
        return ResponseEntity.ok(appService.getTrendingApps());
    }

    @GetMapping("/recent")
    public ResponseEntity<List<AppDto>> getRecent() {
        return ResponseEntity.ok(appService.getRecentlyUpdatedApps());
    }
}
