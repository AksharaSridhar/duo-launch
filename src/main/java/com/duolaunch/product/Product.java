package com.duolaunch.product;

import com.duolaunch.account.Account;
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

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = { "owner_id", "name" }))
public class Product {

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

	/** What one packet costs her to make. Profit can't be worked out without it. */
	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal cost;

	/** Can go below zero when sales are recorded before the batch that was made. */
	@Column(nullable = false, precision = 12, scale = 3)
	private BigDecimal stock;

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
		this.price = price;
		this.cost = cost;
		this.stock = stock;
	}

	public void changeStock(BigDecimal change) {
		stock = stock.add(change);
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

	public BigDecimal getCost() {
		return cost;
	}

	public BigDecimal getStock() {
		return stock;
	}

}
