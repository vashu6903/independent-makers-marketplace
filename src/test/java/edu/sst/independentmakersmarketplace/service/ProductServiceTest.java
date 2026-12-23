package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.ProductCreateRequest;
import edu.sst.independentmakersmarketplace.dto.ProductPatchRequest;
import edu.sst.independentmakersmarketplace.dto.ProductResponse;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

	@Mock
	private ProductRepository productRepository;

	@Mock
	private SellerProfileRepository sellerProfileRepository;

	@InjectMocks
	private ProductService productService;

	@Test
	void create_succeedsWhenOwnerExists() {
		SellerProfile owner = buildProfile(1L);
		when(sellerProfileRepository.findById(1L)).thenReturn(Optional.of(owner));
		when(productRepository.save(any(Product.class))).thenAnswer(inv -> {
			Product saved = inv.getArgument(0);
			setId(saved, 10L);
			return saved;
		});

		ProductCreateRequest request = new ProductCreateRequest();
		request.setName("Glazed tea mug");
		request.setDescription("Handmade blue stoneware mug");
		request.setTags(List.of("drinkware"));
		request.setOwnerId(1L);

		ProductResponse response = productService.create(request);

		assertEquals(10L, response.getId());
		assertEquals("Glazed tea mug", response.getName());
		assertEquals(1L, response.getOwnerId());
		assertEquals(List.of("drinkware"), response.getTags());
	}

	@Test
	void create_unknownOwnerThrowsNotFound() {
		when(sellerProfileRepository.findById(99L)).thenReturn(Optional.empty());

		ProductCreateRequest request = new ProductCreateRequest();
		request.setName("Glazed tea mug");
		request.setDescription("Handmade blue stoneware mug");
		request.setTags(List.of("drinkware"));
		request.setOwnerId(99L);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> productService.create(request));
		assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
	}

	@Test
	void findByOwnerId_unknownOwnerThrowsNotFound() {
		when(sellerProfileRepository.existsById(99L)).thenReturn(false);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> productService.findByOwnerId(99L));
		assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
	}

	@Test
	void patch_preservesUnspecifiedAndExplicitNullFields() {
		SellerProfile owner = buildProfile(1L);
		Product existing = new Product();
		setId(existing, 10L);
		existing.setName("Glazed tea mug");
		existing.setDescription("Handmade blue stoneware mug");
		existing.setTags(Set.of("drinkware"));
		existing.setOwner(owner);

		when(productRepository.findById(10L)).thenReturn(Optional.of(existing));
		when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

		ProductPatchRequest patch = new ProductPatchRequest();
		patch.setName("Cobalt tea mug");
		patch.setDescription(null);

		ProductResponse response = productService.patch(10L, patch);

		assertEquals("Cobalt tea mug", response.getName());
		assertEquals("Handmade blue stoneware mug", response.getDescription());
		assertEquals(List.of("drinkware"), response.getTags());
		assertEquals(1L, response.getOwnerId());
	}

	private SellerProfile buildProfile(Long id) {
		SellerProfile profile = new SellerProfile();
		try {
			Field field = SellerProfile.class.getDeclaredField("id");
			field.setAccessible(true);
			field.set(profile, id);
		} catch (ReflectiveOperationException e) {
			throw new RuntimeException(e);
		}
		profile.setShopName("Clay Studio");
		profile.setEmail("clay@example.test");
		profile.setDescription("Makes ceramic kitchenware");
		profile.setTags(Set.of("ceramics"));
		return profile;
	}

	private void setId(Product product, Long id) {
		try {
			Field field = Product.class.getDeclaredField("id");
			field.setAccessible(true);
			field.set(product, id);
		} catch (ReflectiveOperationException e) {
			throw new RuntimeException(e);
		}
	}
}
