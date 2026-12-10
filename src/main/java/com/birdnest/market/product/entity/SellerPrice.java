package com.birdnest.market.product.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.time.Instant;

/** Price per 100 g of a seller for one product, in whole VND. Maps table {@code seller_price}. */
@Entity
@Table(name = "seller_price")
@IdClass(SellerPriceId.class)
public class SellerPrice {

  private static final int CODE_LENGTH = 20;

  @Id
  @Column(name = "seller_id")
  private Long sellerId;

  @Id
  @Enumerated(EnumType.STRING)
  @Column(name = "product_code", length = CODE_LENGTH)
  private ProductCode productCode;

  @Column(name = "price_per_100g")
  private long pricePer100g;

  @Column(name = "updated_at")
  private Instant updatedAt;

  /** Creates an empty entity for JPA. */
  public SellerPrice() {}

  public Long getSellerId() {
    return sellerId;
  }

  public ProductCode getProductCode() {
    return productCode;
  }

  public long getPricePer100g() {
    return pricePer100g;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }
}
