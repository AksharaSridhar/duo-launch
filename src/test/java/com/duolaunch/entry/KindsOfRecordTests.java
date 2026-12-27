package com.duolaunch.entry;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

class KindsOfRecordTests {

	@Test
	void anOlderDatabaseTakesANewKind() {
		JdbcTemplate old = new JdbcTemplate(new DriverManagerDataSource("jdbc:h2:mem:older;DB_CLOSE_DELAY=-1"));
		old.execute("create table ledger_entry (type varchar(20) not null check (type in ('SALE','PAYMENT')), amount int check (amount >= 0))");
		String saveReturn = "insert into ledger_entry values ('RETURN', 1)";
		assertThatThrownBy(() -> old.update(saveReturn)).hasMessageContaining("Check constraint");

		new KindsOfRecord(old).run(null);
		assertThat(old.update(saveReturn)).isOne();
		// Other rules stay.
		assertThatThrownBy(() -> old.update("insert into ledger_entry values ('SALE', -1)")).hasMessageContaining("Check constraint");
	}

}
