
package com.giantwheel.api.modules.payment.dto;

import java.math.BigDecimal;

public class InitiatePaymentRequest {

    private Long participationId;
    private BigDecimal amount;
    private String paymentMethod;

    public Long getParticipationId() {
        return participationId;
    }

    public void setParticipationId(Long participationId) {
        this.participationId = participationId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}
