package com.duolaunch.entry;

import com.duolaunch.account.Account;
import com.duolaunch.product.Product;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Transient;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** One confirmed line in the business's records. */
@Entity
public class LedgerEntry {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** No getter, so it can never end up in a response. */
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	private Account owner;

	// Plain text, not a database enum, so a new kind of record needs no change to the database. Databases made
	// before payments had an enum of three kinds; Hibernate's schema update changes that column to text on start.
	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(nullable = false, length = 20)
	private EntryType type;

	/** Empty for purchases. */
	@ManyToOne(fetch = FetchType.LAZY)
	@JsonIgnore
	private Product product;

	@Column(nullable = false)
	private String itemName;

	@Column(precision = 12, scale = 3)
	private BigDecimal quantity;

	private String unit;

	/** Rupees in for a sale, rupees out for a purchase, empty for a batch made. */
	@Column(precision = 12, scale = 2)
	private BigDecimal amount;

	/** The product's cost when it was sold, so later cost changes don't rewrite old profits. */
	@Column(precision = 12, scale = 2)
	private BigDecimal unitCost;

	@Column(nullable = false)
	private LocalDate entryDate;

	/** Who bought, for a sale where she named them. */
	@Column(length = 100)
	private String customer;

	/** Rupees of this sale the customer still has to pay. */
	@Column(precision = 12, scale = 2)
	private BigDecimal owed;

	/** Exactly what she said or typed. */
	@Column(length = 1000)
	private String originalText;

	/** The sales a payment went towards. Worked out when her records are listed, never stored. */
	@Transient
	@JsonInclude(JsonInclude.Include.NON_NULL)
	private List<EntryService.Unpaid> paidFor;

	protected LedgerEntry() {
	}

	LedgerEntry(Account owner, EntryType type, Product product, String itemName, BigDecimal quantity, String unit,
			BigDecimal amount, String customer, BigDecimal owed, LocalDate entryDate, String originalText) {
		this.owner = owner;
		this.type = type;
		this.product = product;
		this.itemName = itemName;
		this.quantity = quantity;
		this.unit = unit;
		this.amount = amount;
		this.unitCost = type == EntryType.SALE ? product.getCost() : null;
		this.customer = customer;
		this.owed = owed;
		this.entryDate = entryDate;
		this.originalText = originalText;
	}

	public Long getId() {
		return id;
	}

	public EntryType getType() {
		return type;
	}

	public Product getProduct() {
		return product;
	}

	public String getItemName() {
		return itemName;
	}

	public BigDecimal getQuantity() {
		return quantity;
	}

	public String getUnit() {
		return unit;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public BigDecimal getUnitCost() {
		return unitCost;
	}

	public String getCustomer() {
		return customer;
	}

	public BigDecimal getOwed() {
		return owed;
	}

	public LocalDate getEntryDate() {
		return entryDate;
	}

	public List<EntryService.Unpaid> getPaidFor() {
		return paidFor;
	}

	void setPaidFor(List<EntryService.Unpaid> paidFor) {
		this.paidFor = paidFor;
	}

	public String getOriginalText() {
		return originalText;
	}

}
