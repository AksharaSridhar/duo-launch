package com.duolaunch.product;

import com.duolaunch.account.AccountRepository;
import com.duolaunch.account.SignedInOwner;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/products")
public class ProductController {

	private final ProductRepository products;

	private final ProductPhotoRepository photos;

	private final AccountRepository accounts;

	ProductController(ProductRepository products, ProductPhotoRepository photos, AccountRepository accounts) {
		this.products = products;
		this.photos = photos;
		this.accounts = accounts;
	}

	public record ProductRequest(@NotBlank @Size(max = 100) String name, @Size(max = 100) String tamilName,
			@NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2) BigDecimal price,
			@NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2) BigDecimal cost,
			@NotNull @Digits(integer = 8, fraction = 3) BigDecimal stock,
			@PositiveOrZero @Digits(integer = 8, fraction = 3) BigDecimal lowAt) {

		String cleanName() {
			return name.strip();
		}

		String cleanTamilName() {
			return tamilName == null || tamilName.isBlank() ? null : tamilName.strip();
		}
	}

	@GetMapping
	List<Product> list(@AuthenticationPrincipal SignedInOwner owner) {
		return products.findByOwnerIdOrderByName(owner.id());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	Product create(@AuthenticationPrincipal SignedInOwner owner, @Valid @RequestBody ProductRequest request) {
		requireNameIsFree(owner, request.cleanName(), null);
		Product product = new Product(accounts.getReferenceById(owner.id()), request.cleanName(),
				request.cleanTamilName(), request.price(), request.cost(), request.stock());
		product.remindAt(request.lowAt());
		return products.save(product);
	}

	@PutMapping("/{id}")
	@Transactional
	Product update(@AuthenticationPrincipal SignedInOwner owner, @PathVariable Long id,
			@Valid @RequestBody ProductRequest request) {
		Product product = find(owner, id);
		requireNameIsFree(owner, request.cleanName(), id);
		product.update(request.cleanName(), request.cleanTamilName(), request.price(), request.cost(),
				request.stock());
		product.remindAt(request.lowAt());
		return product;
	}

	/** The address the page uses changes with the picture, so a phone can keep each one. */
	@GetMapping("/{id}/photo")
	ResponseEntity<byte[]> photo(@AuthenticationPrincipal SignedInOwner owner, @PathVariable Long id) {
		find(owner, id);
		return photos.findById(id)
			.map(photo -> ResponseEntity.ok()
				.contentType(MediaType.IMAGE_JPEG)
				.cacheControl(CacheControl.maxAge(Duration.ofDays(1)).cachePrivate())
				.body(photo.getJpeg()))
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No picture"));
	}

	@PostMapping("/{id}/photo")
	@Transactional
	Product keepPhoto(@AuthenticationPrincipal SignedInOwner owner, @PathVariable Long id,
			@RequestParam MultipartFile photo) throws IOException {
		Product product = find(owner, id);
		byte[] file = photo.getBytes();
		if (!ProductPhoto.isSmallJpeg(file)) {
			throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE);
		}
		photos.save(new ProductPhoto(id, file));
		product.photoChanged(true);
		return product;
	}

	@DeleteMapping("/{id}/photo")
	@Transactional
	Product removePhoto(@AuthenticationPrincipal SignedInOwner owner, @PathVariable Long id) {
		Product product = find(owner, id);
		photos.deleteById(id);
		product.photoChanged(false);
		return product;
	}

	private Product find(SignedInOwner owner, Long id) {
		return products.findByIdAndOwnerId(id, owner.id())
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
	}

	private void requireNameIsFree(SignedInOwner owner, String name, Long ownId) {
		products.findByOwnerIdAndNameIgnoreCase(owner.id(), name)
			.filter(other -> !other.getId().equals(ownId))
			.ifPresent(other -> {
				throw new ResponseStatusException(HttpStatus.CONFLICT, "A product with this name already exists");
			});
	}

}
