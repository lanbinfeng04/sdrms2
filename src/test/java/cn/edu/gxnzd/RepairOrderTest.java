package cn.edu.gxnzd;

import org.junit.jupiter.api.Test;

import static cn.edu.gxnzd.RepairStatus.*;

public class RepairOrderTest {
	@Test
	void student_id_test()
	{
		RepairOrder o = new RepairOrder(10);

		assert(o.student() == 10);
	}

	@Test
	void submit_text()
	{
		RepairOrder o = new RepairOrder(0);

		o.update("123456");
		assert(o.content() == "123456");

		assert(o.status() == UNSUBMITTED);
		o.submit();
		assert(o.submit_time() != null);
		assert(o.status() == SUBMITTED);

		o.accept();
		assert(o.status() == ACCEPTED);
	}
}
