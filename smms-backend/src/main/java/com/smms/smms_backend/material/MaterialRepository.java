package com.smms.smms_backend.material;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialRepository extends JpaRepository<Material, Long> {
    List<Material> findByApproved(boolean approved);
    List<Material> findBySubjectIgnoreCaseAndApproved(String subject, boolean approved);
    List<Material> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String title, String description);
}
