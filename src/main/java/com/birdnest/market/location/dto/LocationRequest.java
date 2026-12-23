package com.birdnest.market.location.dto;

import com.birdnest.market.common.ValidationLimits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Body of a seller location change: the province code and the commune code. */
public class LocationRequest {

  @NotBlank
  @Size(max = ValidationLimits.KEY_MAX)
  private String provinceCode;

  @NotBlank
  @Size(max = ValidationLimits.KEY_MAX)
  private String communeCode;

  public String getProvinceCode() {
    return provinceCode;
  }

  public void setProvinceCode(String provinceCode) {
    this.provinceCode = provinceCode;
  }

  public String getCommuneCode() {
    return communeCode;
  }

  public void setCommuneCode(String communeCode) {
    this.communeCode = communeCode;
  }
}
