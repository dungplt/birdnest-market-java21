package com.birdnest.market.location.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A province or a city under the central government. Maps table {@code province}. */
@Entity
@Table(name = "province")
public class Province {

  @Id
  @Column(name = "code")
  private String code;

  @Column(name = "name")
  private String name;

  /** Creates an empty entity for JPA. */
  public Province() {}

  public String getCode() {
    return code;
  }

  public String getName() {
    return name;
  }
}
