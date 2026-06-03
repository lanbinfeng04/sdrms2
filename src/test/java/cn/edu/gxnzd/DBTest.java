package cn.edu.gxnzd;

import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

public class DBTest {
	@Test
	void login_test()
	{
		DB db;
		User u;

		db = new DB();

		u = new Student("name", "password", "addr", "phone");
		db.add_user(u);

		assert(db.login(u.id(), "password") != null);
		assert(db.login(u.id(), "drowssap") == null);
	}

	@Test
	void repair_order_test()
	{
		DB db;
		RepairOrder o;

		db = new DB();

		o = new RepairOrder(0);
		db.add_repair_order(o);
		o = db.repair_order(o.id());
		assert(o != null);
	}
}
