package com.campus.campuslostfound.repository;

import com.campus.campuslostfound.model.Claim;
import com.campus.campuslostfound.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClaimRepository extends JpaRepository<Claim, Long> {
    List<Claim> findByClaimant(User claimant);
}