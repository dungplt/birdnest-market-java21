package com.birdnest.market.setting.dto;

import com.birdnest.market.common.ValidationLimits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** One setting in an update. The key is checked in the service, not by a pattern. */
public class SettingItem {

  @NotBlank
  @Size(max = ValidationLimits.KEY_MAX)
  private String key;

  private BigDecimal value;

  public String getKey() {
    return key;
  }

  public void setKey(String key) {
    this.key = key;
  }

  public BigDecimal getValue() {
    return value;
  }

  public void setValue(BigDecimal value) {
    this.value = value;
  }
}
