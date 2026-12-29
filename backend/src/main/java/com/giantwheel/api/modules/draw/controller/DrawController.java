package com.giantwheel.api.modules.draw.controller;

import com.giantwheel.api.modules.draw.entity.Winner;
import com.giantwheel.api.modules.draw.service.DrawService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/campaigns")
public class DrawController {

    private final DrawService drawService;

    public DrawController(DrawService drawService) {
        this.drawService = drawService;
    }

    @PostMapping("/{campaignId}/rounds/{roundId}/draw")
    @ResponseStatus(HttpStatus.OK)
    public Winner drawWinner(
            @PathVariable Long campaignId,
            @PathVariable Long roundId) {

        return drawService.drawWinner(campaignId, roundId);
    }
}