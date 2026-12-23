package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.ProductCreateRequest;
import edu.sst.independentmakersmarketplace.dto.ProductPatchRequest;
import edu.sst.independentmakersmarketplace.dto.ProductReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.ProductResponse;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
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
public class ProductService {

	private final ProductRepository productRepository;
	private final SellerProfileRepository sellerProfileRepository;

	public ProductService(ProductRepository productRepository, SellerProfileRepository sellerProfileRepository) {
		this.productRepository = productRepository;
		this.sellerProfileRepository = sellerProfileRepository;
	}

	@Transactional
	public ProductResponse create(ProductCreateRequest request) {
		SellerProfile owner = getOwnerOrThrow(request.getOwnerId());

		Product product = new Product();
		product.setName(request.getName().trim());
		product.setDescription(request.getDescription().trim());
		product.setTags(normalizeTags(request.getTags()));
		product.setOwner(owner);

		return toResponse(productRepository.save(product));
	}

	@Transactional(readOnly = true)
	public List<ProductResponse> findAll() {
		return productRepository.findAll().stream()
				.map(this::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public ProductResponse findById(Long id) {
		Product product = getProductOrThrow(id);
		return toResponse(product);
	}

	@Transactional
	public ProductResponse replace(Long id, ProductReplaceRequest request) {
		Product product = getProductOrThrow(id);
		SellerProfile owner = getOwnerOrThrow(request.getOwnerId());

		product.setName(request.getName().trim());
		product.setDescription(request.getDescription().trim());
		product.setTags(normalizeTags(request.getTags()));
		product.setOwner(owner);

		return toResponse(productRepository.save(product));
	}

	@Transactional
	public ProductResponse patch(Long id, ProductPatchRequest request) {
		Product product = getProductOrThrow(id);

		if (request.getName() != null) {
			product.setName(requireNonBlank(request.getName(), "Product name must not be blank"));
		}
		if (request.getDescription() != null) {
			product.setDescription(requireNonBlank(request.getDescription(), "Product description must not be blank"));
		}
		if (request.getTags() != null) {
			product.setTags(normalizeTags(request.getTags()));
		}
		if (request.getOwnerId() != null) {
			product.setOwner(getOwnerOrThrow(request.getOwnerId()));
		}

		return toResponse(productRepository.save(product));
	}

	@Transactional(readOnly = true)
	public List<ProductResponse> searchByTag(String tag) {
		String normalizedTag = requireNonBlank(tag, "Tag query parameter must not be blank");
		return productRepository.findDistinctByTag(normalizedTag).stream()
				.map(this::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public List<ProductResponse> findByOwnerId(Long ownerId) {
		if (!sellerProfileRepository.existsById(ownerId)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Seller profile not found with id: " + ownerId);
		}
		return productRepository.findByOwner_Id(ownerId).stream()
				.map(this::toResponse)
				.toList();
	}

	private Product getProductOrThrow(Long id) {
		return productRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "Product not found with id: " + id));
	}

	private SellerProfile getOwnerOrThrow(Long ownerId) {
		return sellerProfileRepository.findById(ownerId)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "Seller profile not found with id: " + ownerId));
	}

	private String requireNonBlank(String value, String message) {
		if (value == null || value.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
		}
		return value.trim();
	}

	private Set<String> normalizeTags(List<String> tags) {
		if (tags == null || tags.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one category tag is required");
		}
		Set<String> normalized = new LinkedHashSet<>();
		for (String tag : tags) {
			normalized.add(requireNonBlank(tag, "Tag must not be blank"));
		}
		return normalized;
	}

	private ProductResponse toResponse(Product product) {
		return new ProductResponse(
				product.getId(),
				product.getName(),
				product.getDescription(),
				new ArrayList<>(product.getTags()),
				product.getOwner().getId()
		);
	}
}
