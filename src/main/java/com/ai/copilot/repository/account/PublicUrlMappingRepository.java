package com.ai.copilot.repository.account;

import com.ai.copilot.entity.account.PublicUrlMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PublicUrlMappingRepository extends JpaRepository<PublicUrlMapping, Long> {
    Optional<PublicUrlMapping> findByUserId(Long userId);

    Optional<PublicUrlMapping> findByUniqueCode(String uniqueCode);

}
