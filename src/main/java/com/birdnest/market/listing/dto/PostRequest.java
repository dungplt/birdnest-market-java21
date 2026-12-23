package com.birdnest.market.listing.dto;

import com.birdnest.market.common.ValidationLimits;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Body of a post create or edit. An edit replaces the whole post, so all fields are sent. */
public class PostRequest {

  @NotBlank
  @Size(max = ValidationLimits.TITLE_MAX)
  private String title;

  @Size(max = ValidationLimits.DESCRIPTION_MAX)
  private String description;

  @NotNull
  @Size(min = 1, max = ValidationLimits.LISTING_LINES_MAX)
  private List<@NotNull @Valid LineRequest> lines;

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public List<LineRequest> getLines() {
    return lines;
  }

  public void setLines(List<LineRequest> lines) {
    this.lines = lines;
  }
}
