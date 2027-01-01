package com.duolaunch.entry;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {

	/** Her records, newest first. An empty type or product means any. */
	@Query("""
			select e from LedgerEntry e
			where e.owner.id = :ownerId and (:type is null or e.type = :type)
			and (:productId is null or e.product.id = :productId) and e.entryDate between :from and :to
			order by e.id desc""")
	List<LedgerEntry> search(Long ownerId, EntryType type, Long productId, LocalDate from, LocalDate to, Limit limit);

	/** Every sale with a named customer and every payment, oldest first, to work out who owes what. */
	List<LedgerEntry> findByOwnerIdAndCustomerIsNotNullOrderById(Long ownerId);

	Optional<LedgerEntry> findByIdAndOwnerId(Long id, Long ownerId);

	List<LedgerEntry> findByOwnerIdAndEntryDateBetween(Long ownerId, LocalDate from, LocalDate to);

	Optional<LedgerEntry> findFirstByOwnerIdOrderByEntryDateAsc(Long ownerId);

	@Query("""
			select coalesce(sum(e.amount), 0) from LedgerEntry e
			where e.owner.id = :ownerId and e.type = :type and e.entryDate = :date""")
	BigDecimal totalAmount(Long ownerId, EntryType type, LocalDate date);

}
