package com.giantwheel.api.modules.participation.dto;

public class JoinCampaignRequest {

    private Long campaignId;
    private Long tierId;

    public Long getCampaignId() {
        return campaignId;
    }

    public void setCampaignId(Long campaignId) {
        this.campaignId = campaignId;
    }

    public Long getTierId() {
        return tierId;
    }

    public void setTierId(Long tierId) {
        this.tierId = tierId;
    }
}