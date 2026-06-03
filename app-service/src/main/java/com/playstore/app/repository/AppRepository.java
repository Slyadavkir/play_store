package com.playstore.app.repository;

import com.playstore.app.entity.App;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppRepository extends JpaRepository<App, Long> {
    Page<App> findByVisibilityTrue(Pageable pageable);
    
    Page<App> findByNameContainingIgnoreCaseAndVisibilityTrue(String name, Pageable pageable);
    
    Page<App> findByCategoryIgnoreCaseAndVisibilityTrue(String category, Pageable pageable);
    
    Page<App> findByRatingGreaterThanEqualAndVisibilityTrue(Double rating, Pageable pageable);

    List<App> findByOwnerId(Long ownerId);
    
    List<App> findTop5ByVisibilityTrueOrderByDownloadCountDesc();
    
    List<App> findTop5ByVisibilityTrueOrderByReleaseDateDesc();
}
