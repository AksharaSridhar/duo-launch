package com.duolaunch.product;

import com.duolaunch.account.AccountRepository;
import com.duolaunch.account.SignedInOwner;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/products")
public class ProductController {

	private final ProductRepository products;

	private final AccountRepository accounts;

	ProductController(ProductRepository products, AccountRepository accounts) {
		this.products = products;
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
		Product product = products.findByIdAndOwnerId(id, owner.id())
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
		requireNameIsFree(owner, request.cleanName(), id);
		product.update(request.cleanName(), request.cleanTamilName(), request.price(), request.cost(),
				request.stock());
		product.remindAt(request.lowAt());
		return product;
	}

	private void requireNameIsFree(SignedInOwner owner, String name, Long ownId) {
		products.findByOwnerIdAndNameIgnoreCase(owner.id(), name)
			.filter(other -> !other.getId().equals(ownId))
			.ifPresent(other -> {
				throw new ResponseStatusException(HttpStatus.CONFLICT, "A product with this name already exists");
			});
	}

}
