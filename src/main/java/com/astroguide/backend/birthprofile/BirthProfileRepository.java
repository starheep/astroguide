package com.astroguide.backend.birthprofile;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BirthProfileRepository
        extends JpaRepository<BirthProfile, Long> {

    List<BirthProfile> findAllByUser_Id(Long userId);

    Optional<BirthProfile> findByIdAndUser_Id(Long id, Long userId);
}
