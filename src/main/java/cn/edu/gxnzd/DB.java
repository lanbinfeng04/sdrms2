package cn.edu.gxnzd;

import java.util.Vector;

public class DB {
	private Vector<User> _users;
	private Vector<RepairOrder> _repair_orders;
	private Vector<DispatchOrder> _dispatch_orders;

	public DB()
	{
		Student s1;
		Student s2;
		Student s3;
		Student s4;
		Student s5;

		Administrator a1;

		Repairman r1;
		Repairman r2;
		Repairman r3;
		Repairman r4;
		Repairman r5;

		RepairOrder ro1;
		RepairOrder ro2;
		RepairOrder ro3;
		RepairOrder ro4;
		RepairOrder ro5;

		DispatchOrder d1;
		DispatchOrder d2;
		DispatchOrder d3;
		DispatchOrder d4;
		DispatchOrder d5;

		_users = new Vector<User>();
		_repair_orders = new Vector<RepairOrder>();
		_dispatch_orders = new Vector<DispatchOrder>();

		// id: 0
		a1 = new Administrator("a1", "123456");
		add_user(a1);

		s1 = new Student("s1", "123456", "1栋105宿舍", "123456");
		s2 = new Student("s2", "123456", "3栋204宿舍", "123456");
		s3 = new Student("s3", "123456", "2栋202宿舍", "123456");
		s4 = new Student("s4", "123456", "1栋404宿舍", "123456");
		s5 = new Student("s5", "123456", "1栋201宿舍", "123456");
		add_user(s1);
		add_user(s2);
		add_user(s3);
		add_user(s4);
		add_user(s5);

		r1 = new Repairman("r1", "123456");
		r2 = new Repairman("r2", "123456");
		r3 = new Repairman("r3", "123456");
		r4 = new Repairman("r4", "123456");
		r5 = new Repairman("r5", "123456");
		add_user(r1);
		add_user(r2);
		add_user(r3);
		add_user(r4);
		add_user(r5);

		ro1 = new RepairOrder(s1.id());
		ro1.update("Test order 1");
		ro1.submit();

		ro2 = new RepairOrder(s2.id());
		ro2.update("Test order 2");
		ro2.submit();

		ro3 = new RepairOrder(s3.id());
		ro3.update("Test order 3");

		ro4 = new RepairOrder(s4.id());
		ro4.update("Test order 4");
		ro4.submit();

		ro5 = new RepairOrder(s5.id());
		ro5.update("Test order 5");

		add_repair_order(ro1);
		add_repair_order(ro2);
		add_repair_order(ro3);
		add_repair_order(ro4);
		add_repair_order(ro5);

		d1 = new DispatchOrder(ro1.id(), r1.id());
		d1.submit("Test analysis1", "Test process1", "Test result1");

		d2 = new DispatchOrder(ro2.id(), r2.id());
		d2.submit("Test analysis2", "Test process2", "Test result2");

		d3 = new DispatchOrder(ro3.id(), r3.id());
		d3.submit("Test analysis3", "Test process3", "Test result3");

		d4 = new DispatchOrder(ro4.id(), r4.id());
		d4.submit("Test analysis4", "Test process4", "Test result4");

		d5 = new DispatchOrder(ro5.id(), r5.id());
		d5.submit("Test analysis5", "Test process5", "Test result5");

		add_dispatch_order(d1);
		add_dispatch_order(d2);
		add_dispatch_order(d3);
		add_dispatch_order(d4);
		add_dispatch_order(d5);
	}

	public void add_user(User user)
	{
		_users.add(user);
	}

	public User login(int id, String password)
	{
		for (User user : _users) {
			// 查找用户
			if (user.id() == id) {
				// 密码验证
				if (user.authentication(password))
					return user;
				else
					return null;
			}
		}

		return null;
	}

	public User query_user(int id)
	{
		for (User u : _users)
			if (u.id() == id)
				return u;
		
		return null;
	}

	public Vector<User> users()
	{
		return _users;
	}

	public void add_repair_order(RepairOrder order)
	{
		_repair_orders.add(order);
	}

	public RepairOrder repair_order(int id)
	{
		for (RepairOrder order : _repair_orders)
			if (order.id() == id)
				return order;
		return null;
	}

	public Vector<RepairOrder> repair_orders()
	{
		return _repair_orders;
	}

	public void add_dispatch_order(DispatchOrder order)
	{
		_dispatch_orders.add(order);
	}

	public DispatchOrder dispatch_order(int id)
	{
		for (DispatchOrder order : _dispatch_orders)
			if (order.id() == id)
				return order;
		return null;
	}

	public Vector<DispatchOrder> dispatch_orders()
	{
		return _dispatch_orders;
	}
}
