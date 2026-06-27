package com.epam.edp.demo.repository;

import com.epam.edp.demo.entity.TravelAgent;
import com.epam.edp.demo.entity.enums.AccountStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface TravelAgentRepository extends MongoRepository<TravelAgent, String> {

    @Override
    Optional<TravelAgent> findById(String id);

    boolean existsByEmailIgnoreCase(String email);

    Optional<TravelAgent> findByEmailIgnoreCase(String email);

    // Pagination support
    Page<TravelAgent> findAll(Pageable pageable);

    Page<TravelAgent> findByAccountStatusNot(AccountStatus status, Pageable pageable);

    // Status counts
    long countByAccountStatus(AccountStatus status);

    default TravelAgent findAny() {
        return findAll().stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No travel agents found in database"));
    }
}
