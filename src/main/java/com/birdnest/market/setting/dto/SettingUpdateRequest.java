package com.birdnest.market.setting.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/** Body of a settings update: one or more items. */
public class SettingUpdateRequest {

  @NotEmpty
  private List<@Valid @NotNull SettingItem> items;

  public List<SettingItem> getItems() {
    return items;
  }

  public void setItems(List<SettingItem> items) {
    this.items = items;
  }
}
