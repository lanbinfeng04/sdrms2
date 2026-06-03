package cn.edu.gxnzd;

import org.junit.jupiter.api.Test;

public class DispatchOrderTest {
	@Test
	void test()
	{
		DispatchOrder o = new DispatchOrder(10, 20);
		String analysis;
		String process;
		String result;

		assert(o.repair_order() == 10);
		assert(o.repairman() == 20);

		analysis = "analysis";
		process = "process";
		result = "result";
		o.submit(analysis, process, result);
		assert(o.analysis().equals(analysis));
		assert(o.process().equals(process));
		assert(o.result().equals(result));
	}
}
