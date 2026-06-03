package com.playstore.app.service;

import com.playstore.app.dto.AppDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AppService {
    AppDto createApp(AppDto appDto);
    AppDto updateApp(Long appId, AppDto appDto);
    void deleteApp(Long appId);
    AppDto getAppById(Long appId);
    Page<AppDto> getAllApps(Pageable pageable);
    Page<AppDto> searchAppsByName(String name, Pageable pageable);
    Page<AppDto> filterAppsByCategory(String category, Pageable pageable);
    Page<AppDto> filterAppsByRating(Double rating, Pageable pageable);
    List<AppDto> getAppsByOwner(Long ownerId);
    AppDto changeVisibility(Long appId, Boolean visibility);
    AppDto incrementDownloads(Long appId);
    AppDto updateAppRating(Long appId, Double newRating);
    List<AppDto> getTrendingApps();
    List<AppDto> getRecentlyUpdatedApps();
}
