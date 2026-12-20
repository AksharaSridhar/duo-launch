package com.duolaunch.entry;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {

	List<LedgerEntry> findTop20ByOwnerIdOrderByIdDesc(Long ownerId);

	@Query("""
			select coalesce(sum(e.amount), 0) from LedgerEntry e
			where e.owner.id = :ownerId and e.type = :type and e.entryDate = :date""")
	BigDecimal totalAmount(Long ownerId, EntryType type, LocalDate date);

}
