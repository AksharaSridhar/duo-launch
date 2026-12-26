package com.duolaunch.product;

import com.duolaunch.account.Account;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = { "owner_id", "name" }))
public class Product {

	private static final ZoneId INDIA = ZoneId.of("Asia/Kolkata");

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** No getter, so it can never end up in a response. */
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	private Account owner;

	@Column(nullable = false)
	private String name;

	private String tamilName;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal price;

	/** The day she last changed the price. Sales up to then say nothing about the new one. Empty until she does. */
	private LocalDate priceChanged;

	/** What each one costs her to make. Profit can't be worked out without it. */
	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal cost;

	/** Can go below zero when sales are recorded before the batch that was made. */
	@Column(nullable = false, precision = 12, scale = 3)
	private BigDecimal stock;

	/** She is reminded once this many or fewer are left. Empty means no reminder. Older products get the default. */
	@Column(precision = 12, scale = 3)
	@ColumnDefault("3")
	private BigDecimal lowAt = BigDecimal.valueOf(3);

	/** When its picture was last changed, so that phones fetch the new one. Empty while it has none. */
	private Long photo;

	protected Product() {
	}

	public Product(Account owner, String name, String tamilName, BigDecimal price, BigDecimal cost,
			BigDecimal stock) {
		this.owner = owner;
		update(name, tamilName, price, cost, stock);
	}

	public void update(String name, String tamilName, BigDecimal price, BigDecimal cost, BigDecimal stock) {
		this.name = name;
		this.tamilName = tamilName;
		if (this.price != null && this.price.compareTo(price) != 0) {
			priceChanged = LocalDate.now(INDIA);
		}
		this.price = price;
		this.cost = cost;
		this.stock = stock;
	}

	public void changeStock(BigDecimal change) {
		stock = stock.add(change);
	}

	public void remindAt(BigDecimal lowAt) {
		this.lowAt = lowAt;
	}

	public void photoChanged(boolean hasPhoto) {
		photo = hasPhoto ? System.currentTimeMillis() : null;
	}

	public Long getPhoto() {
		return photo;
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getTamilName() {
		return tamilName;
	}

	public BigDecimal getPrice() {
		return price;
	}

	@JsonIgnore
	public LocalDate getPriceChanged() {
		return priceChanged;
	}

	public BigDecimal getCost() {
		return cost;
	}

	public BigDecimal getStock() {
		return stock;
	}

	public BigDecimal getLowAt() {
		return lowAt;
	}

	/** Whether it is time to make more. */
	public boolean isLow() {
		return lowAt != null && stock.compareTo(lowAt) <= 0;
	}

}
