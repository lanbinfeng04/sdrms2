package cn.edu.gxnzd;

import org.junit.jupiter.api.Test;

import static cn.edu.gxnzd.UserType.ADMINISTRATOR;

public class AdministratorTest {
	@Test
	public void user_type_test()
	{
		Administrator a = new Administrator("", "");

		assert(a.user_type() == ADMINISTRATOR);
	}
}
