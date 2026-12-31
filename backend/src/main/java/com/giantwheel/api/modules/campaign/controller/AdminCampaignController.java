package com.giantwheel.api.modules.campaign.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.giantwheel.api.modules.campaign.entity.Campaign;
import com.giantwheel.api.modules.campaign.repository.CampaignRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/api/admin/campaigns")
public class AdminCampaignController {

    private final CampaignRepository repository;

    public AdminCampaignController(CampaignRepository repository) {
        this.repository = repository;
    }

    public record CampaignRequest(
            @NotBlank @Size(max = 100) String name,
            @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal targetAmount,
            @NotNull LocalDate startDate,
            @NotNull LocalDate endDate) {
    }

    @GetMapping
    public List<Campaign> list() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Campaign create(@Valid @RequestBody CampaignRequest request) {
        if (request.endDate().isBefore(request.startDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "End date is before start date");
        }

        Campaign campaign = new Campaign();
        campaign.setName(request.name().trim());
        campaign.setTargetAmount(request.targetAmount());
        campaign.setStartDate(request.startDate());
        campaign.setEndDate(request.endDate());
        return repository.save(campaign);
    }
}