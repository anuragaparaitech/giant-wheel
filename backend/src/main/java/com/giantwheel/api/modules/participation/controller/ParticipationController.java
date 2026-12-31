package com.giantwheel.api.modules.participation.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.giantwheel.api.common.exception.BadRequestException;
import com.giantwheel.api.common.exception.DuplicateResourceException;
import com.giantwheel.api.common.exception.ResourceNotFoundException;
import com.giantwheel.api.modules.campaign.entity.Campaign;
import com.giantwheel.api.modules.campaign.repository.CampaignRepository;
import com.giantwheel.api.modules.participation.entity.Participation;
import com.giantwheel.api.modules.participation.repository.ParticipationRepository;
import com.giantwheel.api.modules.user.entity.User;
import com.giantwheel.api.modules.user.repository.UserRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@RestController
public class ParticipationController {

    // Tier (demo credits) -> wheel weight
    private static final Map<Integer, BigDecimal> WEIGHTS = Map.of(
            1, new BigDecimal("0.5"),
            50, new BigDecimal("2.0"),
            100, new BigDecimal("5.0"));

    private final ParticipationRepository participations;
    private final CampaignRepository campaigns;
    private final UserRepository users;

    public ParticipationController(ParticipationRepository participations,
                                   CampaignRepository campaigns,
                                   UserRepository users) {
        this.participations = participations;
        this.campaigns = campaigns;
        this.users = users;
    }

    public record JoinRequest(@NotNull Long campaignId, @NotNull Integer tier) {
    }

    public record Row(Long id, String userName, String email,
                      String campaignName, Integer tier, BigDecimal weight) {
    }

    @PostMapping("/api/participations")
    @ResponseStatus(HttpStatus.CREATED)
    public Row join(@Valid @RequestBody JoinRequest request,
                    @AuthenticationPrincipal Jwt jwt) {
        BigDecimal weight = WEIGHTS.get(request.tier());
        if (weight == null) {
            throw new BadRequestException("Tier must be 1, 50 or 100");
        }

        Long userId = Long.valueOf(jwt.getSubject());
        User user = users.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!"ACTIVE".equals(user.getStatus().name())) {
            throw new BadRequestException("Account is not active");
        }

        Campaign campaign = campaigns.findById(request.campaignId())
                .orElseThrow(() -> new ResourceNotFoundException("Campaign not found"));
        if (!"ACTIVE".equals(campaign.getStatus())
                || campaign.getEndDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Campaign is closed");
        }

        if (participations.existsByCampaignIdAndUserId(campaign.getId(), userId)) {
            throw new DuplicateResourceException("You already joined this campaign");
        }

        Participation participation = new Participation();
        participation.setCampaign(campaign);
        participation.setUser(user);
        participation.setTier(request.tier());
        participation.setWeight(weight);
        return toRow(participations.save(participation));
    }

    @GetMapping("/api/admin/participations")
    public List<Row> list() {
        return participations.findAll(Sort.by(Sort.Direction.DESC, "id"))
                .stream()
                .map(this::toRow)
                .toList();
    }

    private Row toRow(Participation p) {
        return new Row(p.getId(), p.getUser().getFullName(), p.getUser().getEmail(),
                p.getCampaign().getName(), p.getTier(), p.getWeight());
    }
}