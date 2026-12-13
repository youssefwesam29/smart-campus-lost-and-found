package com.campus.campuslostfound.service;

import com.campus.campuslostfound.model.Claim;
import com.campus.campuslostfound.model.Item;
import com.campus.campuslostfound.model.User;
import com.campus.campuslostfound.repository.ClaimRepository;
import com.campus.campuslostfound.repository.ItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ClaimService {

    @Autowired
    private ClaimRepository claimRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private ActivityLogService activityLogService;

    public boolean submitClaim(Item item, User claimant, String proofDescription) {
        // Prevent duplicate claims by the same user on the same item
        List<Claim> existingClaims = claimRepository.findByClaimant(claimant);
        boolean alreadyClaimed = existingClaims.stream()
                .anyMatch(c -> c.getItem() != null && c.getItem().getId().equals(item.getId()));

        if (alreadyClaimed) {
            return false;
        }

        Claim claim = new Claim();
        claim.setItem(item);
        claim.setClaimant(claimant);
        claim.setProofDescription(proofDescription);
        claim.setStatus("PENDING");
        claim.setTimestamp(LocalDateTime.now());

        claimRepository.save(claim);

        activityLogService.logActivity(
            claimant, 
            "CLAIM_SUBMITTED", 
            "Submitted notice/claim for item: " + item.getTitle()
        );
        return true;
    }

    public Set<Long> getClaimedItemIdsByUser(User user) {
        return claimRepository.findByClaimant(user).stream()
                .filter(c -> c.getItem() != null)
                .map(c -> c.getItem().getId())
                .collect(Collectors.toSet());
    }

    public List<Claim> getClaimsByUser(User user) {
        return claimRepository.findByClaimant(user);
    }

    public List<Claim> getAllClaims() {
        return claimRepository.findAll();
    }

    public void updateClaimStatus(Long claimId, String status, User adminUser) {
        Optional<Claim> claimOpt = claimRepository.findById(claimId);
        if (claimOpt.isPresent()) {
            Claim claim = claimOpt.get();
            claim.setStatus(status);
            claimRepository.save(claim);

            Item item = claim.getItem();
            if ("APPROVED".equalsIgnoreCase(status) && item != null) {
                item.setStatus("RESOLVED");
                itemRepository.save(item);
            }

            activityLogService.logActivity(
                adminUser,
                "CLAIM_" + status.toUpperCase(),
                "Claim ID " + claimId + " for item '" + (item != null ? item.getTitle() : "N/A") + "' was " + status.toLowerCase()
            );
        }
    }
}