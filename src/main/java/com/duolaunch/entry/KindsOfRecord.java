package com.duolaunch.entry;

import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Lets an older database keep new kinds of record. Hibernate adds a rule to the column that allows only the kinds there
 * were when the database was made, and never updates it, so saving a new kind would fail. Java checks the kind anyway.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
class KindsOfRecord implements ApplicationRunner {

	private final JdbcTemplate database;

	KindsOfRecord(JdbcTemplate database) {
		this.database = database;
	}

	@Override
	public void run(ApplicationArguments args) {
		List<String> rules = database.queryForList("""
				select c.constraint_name from information_schema.table_constraints c
				join information_schema.constraint_column_usage u
				on u.constraint_schema = c.constraint_schema and u.constraint_name = c.constraint_name
				where c.constraint_type = 'CHECK' and c.table_schema = current_schema
				and c.table_name = 'LEDGER_ENTRY' and u.column_name = 'TYPE'""", String.class);
		rules.forEach(rule -> database.execute("alter table ledger_entry drop constraint \"" + rule + "\""));
	}

}
