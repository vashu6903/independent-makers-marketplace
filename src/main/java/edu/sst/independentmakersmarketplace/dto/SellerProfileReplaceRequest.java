package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class SellerProfileReplaceRequest {

	@NotBlank(message = "Shop name is required")
	private String shopName;

	@NotBlank(message = "Contact email is required")
	@Email(message = "Contact email must be valid")
	private String email;

	@NotBlank(message = "Shop description is required")
	private String description;

	@NotEmpty(message = "At least one maker category tag is required")
	private List<@NotBlank(message = "Tag must not be blank") String> tags;

	public String getShopName() {
		return shopName;
	}

	public void setShopName(String shopName) {
		this.shopName = shopName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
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
}
