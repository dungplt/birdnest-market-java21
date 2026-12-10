package com.birdnest.market.setting.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** A platform setting. Maps table {@code platform_setting}. */
@Entity
@Table(name = "platform_setting")
public class PlatformSetting {

  @Id
  @Column(name = "setting_key")
  private String settingKey;

  @Column(name = "setting_value")
  private Integer settingValue;

  @Column(name = "updated_by")
  private Long updatedBy;

  @Column(name = "updated_at")
  private Instant updatedAt;

  /** Creates an empty entity for JPA. */
  public PlatformSetting() {}

  public String getSettingKey() {
    return settingKey;
  }

  public void setSettingKey(String settingKey) {
    this.settingKey = settingKey;
  }

  public Integer getSettingValue() {
    return settingValue;
  }

  public void setSettingValue(Integer settingValue) {
    this.settingValue = settingValue;
  }

  public Long getUpdatedBy() {
    return updatedBy;
  }

  public void setUpdatedBy(Long updatedBy) {
    this.updatedBy = updatedBy;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }

  public void setUpdatedAt(Instant updatedAt) {
    this.updatedAt = updatedAt;
  }
}
