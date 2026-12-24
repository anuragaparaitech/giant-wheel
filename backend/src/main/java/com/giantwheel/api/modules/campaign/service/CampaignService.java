
package com.giantwheel.api.modules.campaign.service;

import com.giantwheel.api.modules.campaign.dto.CreateCampaignRequest;
import com.giantwheel.api.modules.campaign.entity.Campaign;
import com.giantwheel.api.modules.campaign.repository.CampaignRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class CampaignService {

    private static final BigDecimal CAMPAIGN_TARGET =
            new BigDecimal("10000");

    private final CampaignRepository campaignRepository;

    public CampaignService(CampaignRepository campaignRepository) {
        this.campaignRepository = campaignRepository;
    }

    // Get all campaigns
    public List<Campaign> getAllCampaigns() {
        return campaignRepository.findAll();
    }

    // Get campaign by ID
    public Campaign getCampaignById(Long id) {
        return campaignRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Campaign not found"));
    }

    // Create campaign
    @Transactional
    public Campaign createCampaign(CreateCampaignRequest request) {

        validateRequest(request);

        Campaign campaign = new Campaign();

        campaign.setName(request.getName().trim());
        campaign.setDescription(request.getDescription());
        campaign.setTargetAmount(CAMPAIGN_TARGET);
        campaign.setCollectedAmount(BigDecimal.ZERO);
        campaign.setStatus("DRAFT");
        campaign.setStartDate(request.getStartDate());
        campaign.setEndDate(request.getEndDate());
        campaign.setEntriesLocked(true);

        return campaignRepository.save(campaign);
    }

    // Update campaign
    @Transactional
    public Campaign updateCampaign(
            Long id, CreateCampaignRequest request) {

        Campaign campaign = getCampaignById(id);

        if (!"DRAFT".equalsIgnoreCase(campaign.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only draft campaigns can be updated");
        }

        validateRequest(request);

        campaign.setName(request.getName().trim());
        campaign.setDescription(request.getDescription());
        campaign.setTargetAmount(CAMPAIGN_TARGET);
        campaign.setStartDate(request.getStartDate());
        campaign.setEndDate(request.getEndDate());

        return campaignRepository.save(campaign);
    }

    // Cancel campaign
    @Transactional
    public void cancelCampaign(Long id) {

        Campaign campaign = getCampaignById(id);

        if ("COMPLETED".equalsIgnoreCase(campaign.getStatus())
                || "CANCELLED".equalsIgnoreCase(campaign.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Campaign is already completed or cancelled");
        }

        campaign.setStatus("CANCELLED");
        campaign.setEntriesLocked(true);

        campaignRepository.save(campaign);
    }

    // Validate campaign request
    private void validateRequest(CreateCampaignRequest request) {

        if (request == null
                || request.getName() == null
                || request.getName().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Campaign name is required");
        }

        if (request.getName().trim().length() > 150) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Campaign name cannot exceed 150 characters");
        }

        if (request.getTargetAmount() == null
                || request.getTargetAmount().compareTo(CAMPAIGN_TARGET) != 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Campaign target must be 10000");
        }

        LocalDate startDate = request.getStartDate();
        LocalDate endDate = request.getEndDate();

        if (startDate != null && endDate != null
                && endDate.isBefore(startDate)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "End date cannot be before start date");
        }
    }
}
