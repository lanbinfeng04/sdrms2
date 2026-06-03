package cn.edu.gxnzd;

import static cn.edu.gxnzd.UserType.ADMINISTRATOR;

public class Administrator extends User {
	Administrator(String name, String password)
	{
		super(name, password);
	}

	@Override
	public UserType user_type() {
		return ADMINISTRATOR;
	}
}
