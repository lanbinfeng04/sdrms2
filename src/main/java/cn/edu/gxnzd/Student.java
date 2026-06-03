package cn.edu.gxnzd;

import static cn.edu.gxnzd.UserType.STUDENT;

public class Student extends User {
	private String _address;
	private String _phone;

	public Student(String name, String password, String address, String phone)
	{
		super(name, password);
		_address = address;
		_phone = phone;
	}

	public String address()
	{
		return _address;
	}

	public String phone()
	{
		return _phone;
	}

	@Override
	public UserType user_type() {
		return STUDENT;
	}
}
