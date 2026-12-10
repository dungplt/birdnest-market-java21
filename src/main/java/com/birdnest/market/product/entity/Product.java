package com.birdnest.market.product.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A nest product with its minimum price. Maps table {@code product}. */
@Entity
@Table(name = "product")
public class Product {

  private static final int CODE_LENGTH = 20;

  @Id
  @Enumerated(EnumType.STRING)
  @Column(name = "code", length = CODE_LENGTH)
  private ProductCode code;

  @Column(name = "min_price_per_100g")
  private long minPricePer100g;

  /** Creates an empty entity for JPA. */
  public Product() {}

  public ProductCode getCode() {
    return code;
  }

  public long getMinPricePer100g() {
    return minPricePer100g;
  }
}
