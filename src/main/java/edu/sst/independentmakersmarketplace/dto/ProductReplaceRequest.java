package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class ProductReplaceRequest {

	@NotBlank(message = "Product name is required")
	private String name;

	@NotBlank(message = "Product description is required")
	private String description;

	@NotEmpty(message = "At least one category tag is required")
	private List<@NotBlank(message = "Tag must not be blank") String> tags;

	@NotNull(message = "Owner ID is required")
	private Long ownerId;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public List<String> getTags() {
		return tags;
	}

	public void setTags(List<String> tags) {
		this.tags = tags;
	}

	public Long getOwnerId() {
		return ownerId;
	}

	public void setOwnerId(Long ownerId) {
		this.ownerId = ownerId;
	}
}
