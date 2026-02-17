package com.example.djerbago.services;

import java.math.BigDecimal;

public interface SystemSettingService {
    BigDecimal getDepositRate();
    BigDecimal getCommissionRate();
    void updateDepositRate(BigDecimal newRate);
    void updateCommissionRate(BigDecimal newRate);
}
