package cn.edu.gxnzd;

import org.junit.jupiter.api.Test;

import static cn.edu.gxnzd.UserType.STUDENT;

public class StudentTest {
	@Test
	void address_test()
	{
		Student s = new Student(null, null, "address", null);

		assert(s.address().equals("address"));
	}

	@Test
	void phone_test()
	{
		Student s = new Student(null, null, null, "123456789");

		assert(s.phone().equals("123456789"));
	}

	@Test
	void user_type_test()
	{
		User u;
		Student s;

		u = new Student(null, null, null, "123456");
		assert(u.user_type() == STUDENT);

		s = (Student)u;
		assert(s.phone().equals("123456"));
	}
}
