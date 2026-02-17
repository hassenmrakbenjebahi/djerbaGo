package com.example.djerbago.services.impl;

import com.example.djerbago.entities.SystemSetting;
import com.example.djerbago.repositories.SystemSettingRepository;
import com.example.djerbago.services.SystemSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class SystemSettingServiceImpl implements SystemSettingService {

    private final SystemSettingRepository repository;
    private final Map<String, BigDecimal> cache = new ConcurrentHashMap<>();

    private static final String DEPOSIT_RATE_KEY = "DEPOSIT_RATE";
    private static final String COMMISSION_RATE_KEY = "COMMISSION_RATE";
    private static final BigDecimal DEFAULT_DEPOSIT_RATE = new BigDecimal("0.20");
    private static final BigDecimal DEFAULT_COMMISSION_RATE = new BigDecimal("0.10");

    @Override
    public BigDecimal getDepositRate() {
        return getRate(DEPOSIT_RATE_KEY, DEFAULT_DEPOSIT_RATE);
    }

    @Override
    public BigDecimal getCommissionRate() {
        return getRate(COMMISSION_RATE_KEY, DEFAULT_COMMISSION_RATE);
    }

    @Override
    @Transactional
    public void updateDepositRate(BigDecimal newRate) {
        updateRate(DEPOSIT_RATE_KEY, newRate, "Deposit rate as a percentage (e.g., 0.20 for 20%)");
    }

    @Override
    @Transactional
    public void updateCommissionRate(BigDecimal newRate) {
        updateRate(COMMISSION_RATE_KEY, newRate, "Platform commission rate as a percentage (e.g., 0.10 for 10%)");
    }

    private BigDecimal getRate(String key, BigDecimal defaultValue) {
        return cache.computeIfAbsent(key, k -> {
            return repository.findById(k)
                    .map(s -> new BigDecimal(s.getSettingValue()))
                    .orElseGet(() -> {
                        // Persist default if not exists
                        updateRateInternal(k, defaultValue, "Auto-initialized default rate");
                        return defaultValue;
                    });
        });
    }

    private void updateRate(String key, BigDecimal value, String description) {
        updateRateInternal(key, value, description);
        cache.put(key, value);
    }

    private void updateRateInternal(String key, BigDecimal value, String description) {
        SystemSetting setting = repository.findById(key)
                .orElse(SystemSetting.builder().settingKey(key).build());
        setting.setSettingValue(value.toPlainString());
        setting.setDescription(description);
        repository.save(setting);
    }
}
