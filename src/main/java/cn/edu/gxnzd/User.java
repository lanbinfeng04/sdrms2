package cn.edu.gxnzd;

import static cn.edu.gxnzd.UserType.INVALID;

public class User {
	private static int _next_id = 0;

	private static int next_id()
	{
		return _next_id++;
	}

	private int _id;
	private String _name;
	private int _password_hash;

	public User(String name, String password)
	{
		_id = next_id();
		_name = name;
		if (password == null)
			password = "";
		_password_hash = password.hashCode();
	}

	public int id()
	{
		return _id;
	}

	public String name()
	{
		return _name;
	}

	public boolean authentication(String password)
	{
		return _password_hash == password.hashCode();
	}

	public void password(String password)
	{
		_password_hash = password.hashCode();
	}

	public UserType user_type()
	{
		return INVALID;
	}

	public void update(String name)
	{
		_name = name;
	}
}
