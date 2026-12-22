
package com.giantwheel.api.modules.campaign.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "contribution_tiers")
public class ContributionTier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private BigDecimal amount;

    private String color;

    private boolean isActive = true;

    public ContributionTier() {
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}
