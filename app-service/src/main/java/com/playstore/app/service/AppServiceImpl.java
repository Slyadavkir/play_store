package com.playstore.app.service;

import com.playstore.app.dto.AppDto;
import com.playstore.app.entity.App;
import com.playstore.app.exception.ResourceNotFoundException;
import com.playstore.app.repository.AppRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class AppServiceImpl implements AppService {

    private final AppRepository appRepository;

    @Autowired
    public AppServiceImpl(AppRepository appRepository) {
        this.appRepository = appRepository;
    }

    @Override
    public AppDto createApp(AppDto appDto) {
        App app = App.builder()
                .name(appDto.getName())
                .description(appDto.getDescription())
                .version(appDto.getVersion())
                .releaseDate(LocalDate.now())
                .rating(0.0)
                .category(appDto.getCategory())
                .visibility(appDto.getVisibility() != null ? appDto.getVisibility() : true)
                .downloadCount(0)
                .ownerId(appDto.getOwnerId())
                .build();
        App savedApp = appRepository.save(app);
        return mapToDto(savedApp);
    }

    @Override
    public AppDto updateApp(Long appId, AppDto appDto) {
        App app = appRepository.findById(appId)
                .orElseThrow(() -> new ResourceNotFoundException("App", "id", appId));
        app.setName(appDto.getName());
        app.setDescription(appDto.getDescription());
        app.setVersion(appDto.getVersion());
        app.setCategory(appDto.getCategory());
        if (appDto.getVisibility() != null) {
            app.setVisibility(appDto.getVisibility());
        }
        App updatedApp = appRepository.save(app);
        return mapToDto(updatedApp);
    }

    @Override
    public void deleteApp(Long appId) {
        App app = appRepository.findById(appId)
                .orElseThrow(() -> new ResourceNotFoundException("App", "id", appId));
        appRepository.delete(app);
    }

    @Override
    public AppDto getAppById(Long appId) {
        App app = appRepository.findById(appId)
                .orElseThrow(() -> new ResourceNotFoundException("App", "id", appId));
        return mapToDto(app);
    }

    @Override
    public Page<AppDto> getAllApps(Pageable pageable) {
        return appRepository.findByVisibilityTrue(pageable).map(this::mapToDto);
    }

    @Override
    public Page<AppDto> searchAppsByName(String name, Pageable pageable) {
        return appRepository.findByNameContainingIgnoreCaseAndVisibilityTrue(name, pageable).map(this::mapToDto);
    }

    @Override
    public Page<AppDto> filterAppsByCategory(String category, Pageable pageable) {
        return appRepository.findByCategoryIgnoreCaseAndVisibilityTrue(category, pageable).map(this::mapToDto);
    }

    @Override
    public Page<AppDto> filterAppsByRating(Double rating, Pageable pageable) {
        return appRepository.findByRatingGreaterThanEqualAndVisibilityTrue(rating, pageable).map(this::mapToDto);
    }

    @Override
    public List<AppDto> getAppsByOwner(Long ownerId) {
        return appRepository.findByOwnerId(ownerId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public AppDto changeVisibility(Long appId, Boolean visibility) {
        App app = appRepository.findById(appId)
                .orElseThrow(() -> new ResourceNotFoundException("App", "id", appId));
        app.setVisibility(visibility);
        App savedApp = appRepository.save(app);
        return mapToDto(savedApp);
    }

    @Override
    public AppDto incrementDownloads(Long appId) {
        App app = appRepository.findById(appId)
                .orElseThrow(() -> new ResourceNotFoundException("App", "id", appId));
        app.setDownloadCount(app.getDownloadCount() + 1);
        App savedApp = appRepository.save(app);
        return mapToDto(savedApp);
    }

    @Override
    public AppDto updateAppRating(Long appId, Double newRating) {
        App app = appRepository.findById(appId)
                .orElseThrow(() -> new ResourceNotFoundException("App", "id", appId));
        app.setRating(newRating);
        App savedApp = appRepository.save(app);
        return mapToDto(savedApp);
    }

    @Override
    public List<AppDto> getTrendingApps() {
        return appRepository.findTop5ByVisibilityTrueOrderByDownloadCountDesc().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<AppDto> getRecentlyUpdatedApps() {
        return appRepository.findTop5ByVisibilityTrueOrderByReleaseDateDesc().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private AppDto mapToDto(App app) {
        return AppDto.builder()
                .id(app.getId())
                .name(app.getName())
                .description(app.getDescription())
                .version(app.getVersion())
                .releaseDate(app.getReleaseDate())
                .rating(app.getRating())
                .category(app.getCategory())
                .visibility(app.getVisibility())
                .downloadCount(app.getDownloadCount())
                .ownerId(app.getOwnerId())
                .build();
    }
}
