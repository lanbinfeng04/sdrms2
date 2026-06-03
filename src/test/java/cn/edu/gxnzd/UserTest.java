package cn.edu.gxnzd;

import org.junit.jupiter.api.Test;

import static cn.edu.gxnzd.UserType.INVALID;

public class UserTest {
	@Test
	void name_test()
	{
		User u = new User("u1", "");

		assert(u.name() == "u1");
	}

	@Test
	void authentication_test()
	{
		User u = new User("", "123456");

		assert(u.authentication("123456"));
		assert(!u.authentication("654321"));

		u.password("654321");

		assert(!u.authentication("123456"));
		assert(u.authentication("654321"));
	}

	@Test
	void user_type_test()
	{
		User u = new User("", "");

		assert(u.user_type() == INVALID);
	}

	@Test
	void update_test()
	{
		User u = new User("", "");

		u.update("name");
		assert(u.name().equals("name"));
	}
}
