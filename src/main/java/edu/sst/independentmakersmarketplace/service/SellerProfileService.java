package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.SellerProfileCreateRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePatchRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileResponse;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class SellerProfileService {

	private final SellerProfileRepository sellerProfileRepository;

	public SellerProfileService(SellerProfileRepository sellerProfileRepository) {
		this.sellerProfileRepository = sellerProfileRepository;
	}

	@Transactional
	public SellerProfileResponse create(SellerProfileCreateRequest request) {
		String email = request.getEmail().trim();
		if (sellerProfileRepository.findByEmailIgnoreCase(email).isPresent()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email is already in use");
		}

		SellerProfile profile = new SellerProfile();
		profile.setShopName(request.getShopName().trim());
		profile.setEmail(email);
		profile.setDescription(request.getDescription().trim());
		profile.setTags(normalizeTags(request.getTags()));

		return toResponse(sellerProfileRepository.save(profile));
	}

	@Transactional(readOnly = true)
	public List<SellerProfileResponse> findAll() {
		return sellerProfileRepository.findAll().stream()
				.map(this::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public SellerProfileResponse findById(Long id) {
		SellerProfile profile = getProfileOrThrow(id);
		return toResponse(profile);
	}

	@Transactional
	public SellerProfileResponse replace(Long id, SellerProfileReplaceRequest request) {
		SellerProfile profile = getProfileOrThrow(id);
		String email = request.getEmail().trim();
		ensureEmailAvailableForUpdate(id, email);

		profile.setShopName(request.getShopName().trim());
		profile.setEmail(email);
		profile.setDescription(request.getDescription().trim());
		profile.setTags(normalizeTags(request.getTags()));

		return toResponse(sellerProfileRepository.save(profile));
	}

	@Transactional
	public SellerProfileResponse patch(Long id, SellerProfilePatchRequest request) {
		SellerProfile profile = getProfileOrThrow(id);

		if (request.getShopName() != null) {
			String shopName = requireNonBlank(request.getShopName(), "Shop name must not be blank");
			profile.setShopName(shopName);
		}
		if (request.getEmail() != null) {
			String email = requireNonBlank(request.getEmail(), "Contact email must not be blank");
			ensureEmailAvailableForUpdate(id, email);
			profile.setEmail(email);
		}
		if (request.getDescription() != null) {
			String description = requireNonBlank(request.getDescription(), "Shop description must not be blank");
			profile.setDescription(description);
		}
		if (request.getTags() != null) {
			profile.setTags(normalizeTags(request.getTags()));
		}

		return toResponse(sellerProfileRepository.save(profile));
	}

	@Transactional(readOnly = true)
	public List<SellerProfileResponse> searchByTag(String tag) {
		String normalizedTag = requireNonBlank(tag, "Tag query parameter must not be blank");
		return sellerProfileRepository.findDistinctByTag(normalizedTag).stream()
				.map(this::toResponse)
				.toList();
	}

	private SellerProfile getProfileOrThrow(Long id) {
		return sellerProfileRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "Seller profile not found with id: " + id));
	}

	private void ensureEmailAvailableForUpdate(Long id, String email) {
		sellerProfileRepository.findByEmailIgnoreCase(email)
				.filter(existing -> !existing.getId().equals(id))
				.ifPresent(existing -> {
					throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email is already in use");
				});
	}

	private String requireNonBlank(String value, String message) {
		if (value == null || value.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
		}
		return value.trim();
	}

	private Set<String> normalizeTags(List<String> tags) {
		if (tags == null || tags.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one maker category tag is required");
		}
		Set<String> normalized = new LinkedHashSet<>();
		for (String tag : tags) {
			normalized.add(requireNonBlank(tag, "Tag must not be blank"));
		}
		return normalized;
	}

	private SellerProfileResponse toResponse(SellerProfile profile) {
		return new SellerProfileResponse(
				profile.getId(),
				profile.getShopName(),
				profile.getEmail(),
				profile.getDescription(),
				new ArrayList<>(profile.getTags())
		);
	}
}
