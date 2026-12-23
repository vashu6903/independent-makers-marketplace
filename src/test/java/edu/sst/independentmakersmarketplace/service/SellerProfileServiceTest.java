package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.SellerProfileCreateRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePatchRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileResponse;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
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
class SellerProfileServiceTest {

	@Mock
	private SellerProfileRepository sellerProfileRepository;

	@InjectMocks
	private SellerProfileService sellerProfileService;

	@Test
	void create_succeedsAndMapsResponse() {
		SellerProfileCreateRequest request = new SellerProfileCreateRequest();
		request.setShopName("Clay Studio");
		request.setEmail("clay@example.test");
		request.setDescription("Makes ceramic kitchenware");
		request.setTags(List.of("ceramics"));

		when(sellerProfileRepository.findByEmailIgnoreCase("clay@example.test")).thenReturn(Optional.empty());
		when(sellerProfileRepository.save(any(SellerProfile.class))).thenAnswer(inv -> {
			SellerProfile saved = inv.getArgument(0);
			setId(saved, 1L);
			return saved;
		});

		SellerProfileResponse response = sellerProfileService.create(request);

		assertEquals(1L, response.getId());
		assertEquals("Clay Studio", response.getShopName());
		assertEquals("clay@example.test", response.getEmail());
		assertEquals(List.of("ceramics"), response.getTags());
	}

	@Test
	void create_duplicateEmailThrowsConflict() {
		SellerProfileCreateRequest request = new SellerProfileCreateRequest();
		request.setShopName("Clay Studio");
		request.setEmail("CLAY@example.test");
		request.setDescription("Makes ceramic kitchenware");
		request.setTags(List.of("ceramics"));

		SellerProfile existing = buildProfile(1L, "Clay Studio", "clay@example.test", "Desc", Set.of("ceramics"));
		when(sellerProfileRepository.findByEmailIgnoreCase("CLAY@example.test")).thenReturn(Optional.of(existing));

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> sellerProfileService.create(request));
		assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
	}

	@Test
	void findById_missingThrowsNotFound() {
		when(sellerProfileRepository.findById(99L)).thenReturn(Optional.empty());

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> sellerProfileService.findById(99L));
		assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
	}

	@Test
	void patch_preservesUnspecifiedAndExplicitNullFields() {
		SellerProfile existing = buildProfile(1L, "Clay Studio", "clay@example.test", "Old desc", Set.of("ceramics"));
		when(sellerProfileRepository.findById(1L)).thenReturn(Optional.of(existing));
		when(sellerProfileRepository.save(any(SellerProfile.class))).thenAnswer(inv -> inv.getArgument(0));

		SellerProfilePatchRequest patch = new SellerProfilePatchRequest();
		patch.setDescription("Updated desc");
		patch.setShopName(null);

		SellerProfileResponse response = sellerProfileService.patch(1L, patch);

		assertEquals("Clay Studio", response.getShopName());
		assertEquals("clay@example.test", response.getEmail());
		assertEquals("Updated desc", response.getDescription());
		assertEquals(List.of("ceramics"), response.getTags());
	}

	@Test
	void replace_updatesAllEditableFields() {
		SellerProfile existing = buildProfile(1L, "Clay Studio", "clay@example.test", "Old desc", Set.of("ceramics"));
		when(sellerProfileRepository.findById(1L)).thenReturn(Optional.of(existing));
		when(sellerProfileRepository.findByEmailIgnoreCase("clay@example.test")).thenReturn(Optional.of(existing));
		when(sellerProfileRepository.save(any(SellerProfile.class))).thenAnswer(inv -> inv.getArgument(0));

		SellerProfileReplaceRequest replace = new SellerProfileReplaceRequest();
		replace.setShopName("Clay Studio Collective");
		replace.setEmail("clay@example.test");
		replace.setDescription("New desc");
		replace.setTags(List.of("ceramics", "pottery"));

		SellerProfileResponse response = sellerProfileService.replace(1L, replace);

		assertEquals("Clay Studio Collective", response.getShopName());
		assertEquals("New desc", response.getDescription());
		assertEquals(List.of("ceramics", "pottery"), response.getTags());
	}

	@Test
	void searchByTag_blankTagThrowsBadRequest() {
		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> sellerProfileService.searchByTag("   "));
		assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
	}

	private SellerProfile buildProfile(Long id, String shopName, String email, String description, Set<String> tags) {
		SellerProfile profile = new SellerProfile();
		setId(profile, id);
		profile.setShopName(shopName);
		profile.setEmail(email);
		profile.setDescription(description);
		profile.setTags(tags);
		return profile;
	}

	private void setId(SellerProfile profile, Long id) {
		try {
			Field field = SellerProfile.class.getDeclaredField("id");
			field.setAccessible(true);
			field.set(profile, id);
		} catch (ReflectiveOperationException e) {
			throw new RuntimeException(e);
		}
	}
}
