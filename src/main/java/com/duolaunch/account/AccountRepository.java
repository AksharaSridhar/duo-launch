package com.duolaunch.account;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface AccountRepository extends JpaRepository<Account, Long> {

	boolean existsByMobile(String mobile);

	Optional<Account> findByMobile(String mobile);

	/** Makes PIN checks wait for each other, so many guesses at once can't get past the limit. */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select a from Account a where a.id = :id")
	Optional<Account> lockById(Long id);

}
