package cn.edu.gxnzd;

import org.junit.jupiter.api.Test;

import static cn.edu.gxnzd.UserType.REPAIRMAN;

public class RepairmanTest {
	@Test
	void user_type_test()
	{
		User u = new Repairman("", "");

		assert(u.user_type() == REPAIRMAN);
	}

}
