package com.birdnest.market.product.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.time.Instant;

/** Quantity on hand of a seller for one product, in grams. Maps table {@code seller_stock}. */
@Entity
@Table(name = "seller_stock")
@IdClass(SellerStockId.class)
public class SellerStock {

  private static final int CODE_LENGTH = 20;

  @Id
  @Column(name = "seller_id")
  private Long sellerId;

  @Id
  @Enumerated(EnumType.STRING)
  @Column(name = "product_code", length = CODE_LENGTH)
  private ProductCode productCode;

  @Column(name = "grams")
  private long grams;

  @Column(name = "updated_at")
  private Instant updatedAt;

  /** Creates an empty entity for JPA. */
  public SellerStock() {}

  public Long getSellerId() {
    return sellerId;
  }

  public ProductCode getProductCode() {
    return productCode;
  }

  public long getGrams() {
    return grams;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }
}
