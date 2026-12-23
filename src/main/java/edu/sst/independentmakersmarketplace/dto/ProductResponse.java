package edu.sst.independentmakersmarketplace.dto;

import java.util.List;

public class ProductResponse {

	private Long id;
	private String name;
	private String description;
	private List<String> tags;
	private Long ownerId;

	public ProductResponse(Long id, String name, String description, List<String> tags, Long ownerId) {
		this.id = id;
		this.name = name;
		this.description = description;
		this.tags = tags;
		this.ownerId = ownerId;
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public List<String> getTags() {
		return tags;
	}

	public Long getOwnerId() {
		return ownerId;
	}
}
