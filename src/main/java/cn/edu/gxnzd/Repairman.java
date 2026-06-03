package cn.edu.gxnzd;

import static cn.edu.gxnzd.UserType.REPAIRMAN;

public class Repairman extends User {
	public Repairman(String name, String password)
	{
		super(name, password);
	}

	@Override
	public UserType user_type() {
		return REPAIRMAN;
	}
}
