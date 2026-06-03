package cn.edu.gxnzd;

import java.util.Scanner;
import java.util.Vector;
import java.util.Collections;
import java.util.Comparator;

import static cn.edu.gxnzd.UserType.*;

/**
 * 学生宿舍报修信息管理系统
 * 作者：兰彬峰
 * 学号：2531020120125
 */
public class App {
	private static Scanner scan = new Scanner(System.in);
	private static DB db = new DB();

	public static void main(String[] args)
	{
		int opt;

		// 显示作者信息
		System.out.println("========================================");
		System.out.println("     学生宿舍报修信息管理系统");
		System.out.println("----------------------------------------");
		System.out.println("       作者：兰彬峰");
		System.out.println("       学号：2531020120125");
		System.out.println("========================================\n");

		do {
			System.out.print("主菜单 (1 查看帮助) :> ");
			opt = scan.nextInt();
			if (opt == 1) {
				System.out.println("0 退出系统");
				System.out.println("1 帮助");
				System.out.println("2 登录");
			} else if (opt == 2) {
				login();
			}
		} while (opt != 0);

		System.out.println("感谢使用本系统，再见！");
	}

	public static void login()
	{
		User u;
		int id;
		String password;

		System.out.print("请输入用户ID: ");
		id = scan.nextInt();
		System.out.print("请输入密码: ");
		password = scan.next();

		u = db.login(id, password);
		if (u == null) {
			System.err.println("用户名或密码错误，登录失败");
		} else {
			if (u.user_type() == STUDENT)
				student_login((Student)u);
			else if (u.user_type() == ADMINISTRATOR)
				administrator_login((Administrator)u);
			else if (u.user_type() == REPAIRMAN)
				repairman_login((Repairman)u);
		}
	}

	// ==================== 学生端功能 ====================
	private static void student_login(Student s)
	{
		int opt;
		do {
			System.out.print("学生菜单 (1 查看帮助) :> ");
			opt = scan.nextInt();

			if (opt == 1) {
				System.out.println("0 退出登录");
				System.out.println("1 帮助");
				System.out.println("2 创建报修单");
				System.out.println("3 查看我的报修单");
				System.out.println("4 修改报修单（仅草稿状态）");
				System.out.println("5 提交报修单");
			} else if (opt == 2) {
				create_repair_order(s);
			} else if (opt == 3) {
				view_my_repair_orders(s);
			} else if (opt == 4) {
				update_repair_order(s);
			} else if (opt == 5) {
				submit_repair_order(s);
			}
		} while (opt != 0);
	}

	private static void create_repair_order(Student s)
	{
		String content;
		System.out.print("请输入报修内容:> ");
		content = scan.next();

		RepairOrder order = new RepairOrder(s.id());
		order.update(content);
		db.add_repair_order(order);
		System.out.printf("报修单已创建（草稿状态），单号: %d\n", order.id());
	}

	/**
	 * 按时间倒序排序报修单
	 */
	private static void sortRepairOrdersByTimeDesc(Vector<RepairOrder> orders)
	{
		Collections.sort(orders, new Comparator<RepairOrder>() {
			@Override
			public int compare(RepairOrder o1, RepairOrder o2) {
				// 处理 submit_time 为 null 的情况（草稿单）
				if (o1.submit_time() == null && o2.submit_time() == null) {
					return 0;
				}
				if (o1.submit_time() == null) {
					return 1;  // 草稿单排在后面
				}
				if (o2.submit_time() == null) {
					return -1; // 草稿单排在后面
				}
				// 按时间倒序（后提交的在前）
				return o2.submit_time().compareTo(o1.submit_time());
			}
		});
	}

	private static void view_my_repair_orders(Student s)
	{
		Vector<RepairOrder> orders = db.repair_orders();
		Vector<RepairOrder> myOrders = new Vector<>();

		// 筛选本人的报修单
		for (RepairOrder order : orders) {
			if (order.student() == s.id()) {
				myOrders.add(order);
			}
		}

		// 按时间倒序排序
		sortRepairOrdersByTimeDesc(myOrders);

		System.out.println("===== 我的报修单（按时间倒序）=====");
		if (myOrders.isEmpty()) {
			System.out.println("暂无报修记录");
			return;
		}

		for (RepairOrder order : myOrders) {
			String statusStr;
			switch (order.status()) {
				case UNSUBMITTED: statusStr = "草稿"; break;
				case SUBMITTED: statusStr = "待受理"; break;
				case ACCEPTED: statusStr = "已派工"; break;
				default: statusStr = "未知";
			}
			System.out.printf("单号: %d, 内容: %s, 状态: %s", order.id(), order.content(), statusStr);
			if (order.submit_time() != null) {
				System.out.printf(", 提交时间: %s", order.submit_time());
			}
			System.out.println();

			// 如果有派工单且已完成，显示维修信息
			for (DispatchOrder d : db.dispatch_orders()) {
				if (d.repair_order() == order.id() && d.status() == DispatchStatus.COMPLETED) {
					System.out.printf("  维修分析: %s\n", d.analysis());
					System.out.printf("  维修过程: %s\n", d.process());
					System.out.printf("  维修结果: %s\n", d.result());
				}
			}
		}
	}

	private static void update_repair_order(Student s)
	{
		int orderId;
		RepairOrder order;

		System.out.print("请输入要修改的报修单号:> ");
		orderId = scan.nextInt();
		order = db.repair_order(orderId);

		if (order == null || order.student() != s.id()) {
			System.err.println("无效的单号或无权限修改");
			return;
		}

		if (order.status() != RepairStatus.UNSUBMITTED) {
			System.err.println("只有草稿状态的报修单可以修改");
			return;
		}

		System.out.print("请输入新的报修内容:> ");
		String content = scan.next();
		order.update(content);
		System.out.println("修改成功");
	}

	private static void submit_repair_order(Student s)
	{
		int orderId;
		RepairOrder order;

		System.out.print("请输入要提交的报修单号:> ");
		orderId = scan.nextInt();
		order = db.repair_order(orderId);

		if (order == null || order.student() != s.id()) {
			System.err.println("无效的单号或无权限操作");
			return;
		}

		if (order.status() != RepairStatus.UNSUBMITTED) {
			System.err.println("该报修单已提交，无法重复提交");
			return;
		}

		order.submit();
		System.out.println("报修单已提交，等待管理员派工");
	}

	// ==================== 管理员端功能 ====================
	private static void administrator_login(Administrator a)
	{
		int opt;

		do {
			System.out.print("管理员菜单 (1 查看帮助):> ");
			opt = scan.nextInt();

			if (opt == 1) {
				System.out.println("0 退出登录");
				System.out.println("1 帮助");
				System.out.println("2 学生管理");
				System.out.println("3 维修员管理");
				System.out.println("4 报修单查询");
				System.out.println("5 派工");
			} else if (opt == 2) {
				student_management_menu();
			} else if (opt == 3) {
				repairman_management_menu();
			} else if (opt == 4) {
				repair_order_query();
			} else if (opt == 5) {
				dispatch_order();
			}
		} while (opt != 0);
	}

	private static void student_management_menu()
	{
		int opt;

		do {
			System.out.print("学生管理 (1 查看帮助):> ");
			opt = scan.nextInt();

			if (opt == 1) {
				System.out.println("0 返回上级菜单");
				System.out.println("1 帮助");
				System.out.println("2 添加学生");
				System.out.println("3 查询学生");
				System.out.println("4 查看所有学生ID列表");
				System.out.println("5 修改学生密码");
			} else if (opt == 2) {
				add_student();
			} else if (opt == 3) {
				query_student();
			} else if (opt == 4) {
				print_student_id_list();
			} else if (opt == 5) {
				update_student_password();
			}
		} while (opt != 0);
	}

	private static void add_student()
	{
		Student s;
		String name;
		String password;
		String address;
		String phone;

		System.out.print("请输入姓名:> ");
		name = scan.next();
		System.out.print("请输入密码:> ");
		password = scan.next();
		System.out.print("请输入宿舍地址（如：1栋105宿舍）:> ");
		address = scan.next();
		System.out.print("请输入联系电话:> ");
		phone = scan.next();

		s = new Student(name, password, address, phone);
		db.add_user(s);
		System.out.printf("添加成功，新学生ID: %d\n", s.id());
	}

	private static void query_student()
	{
		int id;
		User res;

		System.out.print("请输入学生ID:> ");
		id = scan.nextInt();

		res = db.query_user(id);
		if (res == null || res.user_type() != STUDENT) {
			System.err.println("无效的学生ID");
		} else {
			Student s = (Student)res;

			System.out.printf("ID: %d, 姓名: %s, 地址: %s, 电话: %s\n",
				s.id(), s.name(), s.address(), s.phone());
		}
	}

	private static void print_student_id_list()
	{
		Vector<User> users = db.users();

		System.out.println("===== 所有学生ID =====");
		for (User u : users)
			if (u.user_type() == STUDENT)
				System.out.println(u.id());
	}

	private static void update_student_password()
	{
		Student s;
		int id;
		String password;
		User res;

		System.out.print("请输入学生ID:> ");
		id = scan.nextInt();

		res = db.query_user(id);
		if (res == null || res.user_type() != STUDENT) {
			System.err.println("无效的学生ID");
			return;
		}

		s = (Student)res;
		System.out.print("请输入新密码:> ");
		password = scan.next();
		s.password(password);
		System.out.println("密码修改成功");
	}

	private static void repairman_management_menu()
	{
		int opt;

		do {
			System.out.print("维修员管理 (1 查看帮助):> ");
			opt = scan.nextInt();

			if (opt == 1) {
				System.out.println("0 返回上级菜单");
				System.out.println("1 帮助");
				System.out.println("2 添加维修员");
				System.out.println("3 查询维修员");
				System.out.println("4 查看所有维修员ID列表");
				System.out.println("5 修改维修员密码");
			} else if (opt == 2) {
				add_repairman();
			} else if (opt == 3) {
				query_repairman();
			} else if (opt == 4) {
				print_repairman_id_list();
			} else if (opt == 5) {
				update_repairman_password();
			}
		} while (opt != 0);
	}

	private static void add_repairman()
	{
		Repairman r;
		String name;
		String password;

		System.out.print("请输入姓名:> ");
		name = scan.next();
		System.out.print("请输入密码:> ");
		password = scan.next();

		r = new Repairman(name, password);
		db.add_user(r);
		System.out.printf("添加成功，新维修员ID: %d\n", r.id());
	}

	private static void query_repairman()
	{
		User res;
		int id;

		System.out.print("请输入维修员ID:> ");
		id = scan.nextInt();
		res = db.query_user(id);

		if (res == null || res.user_type() != REPAIRMAN) {
			System.err.println("无效的维修员ID");
		} else {
			Repairman r = (Repairman)res;

			System.out.printf("ID: %d, 姓名: %s\n", r.id(), r.name());
		}
	}

	private static void print_repairman_id_list()
	{
		Vector<User> users = db.users();

		System.out.println("===== 所有维修员ID =====");
		for (User u : users)
			if (u.user_type() == REPAIRMAN)
				System.out.println(u.id());
	}

	private static void update_repairman_password()
	{
		int id;
		User res;

		System.out.print("请输入维修员ID:> ");
		id = scan.nextInt();

		res = db.query_user(id);
		if (res == null || res.user_type() != REPAIRMAN) {
			System.err.println("无效的维修员ID");
		} else {
			Repairman r = (Repairman)res;
			String password;

			System.out.print("请输入新密码:> ");
			password = scan.next();

			r.password(password);
			System.out.println("密码修改成功");
		}
	}

	// ==================== 派工功能 ====================
	private static void dispatch_order()
	{
		Vector<RepairOrder> orders = db.repair_orders();
		Vector<Repairman> repairmen = new Vector<>();

		// 获取所有维修员
		for (User u : db.users()) {
			if (u.user_type() == REPAIRMAN) {
				repairmen.add((Repairman) u);
			}
		}

		if (repairmen.isEmpty()) {
			System.err.println("没有可用的维修员，请先添加维修员");
			return;
		}

		System.out.println("===== 待受理报修单 =====");

		// 收集待受理报修单
		Vector<RepairOrder> submittedOrders = new Vector<>();
		for (RepairOrder order : orders) {
			if (order.status() == RepairStatus.SUBMITTED) {
				submittedOrders.add(order);
			}
		}

		// 按时间倒序排序
		sortRepairOrdersByTimeDesc(submittedOrders);

		boolean hasPending = false;
		for (RepairOrder order : submittedOrders) {
			hasPending = true;
			Student s = (Student) db.query_user(order.student());
			System.out.printf("单号: %d, 报修人: %s, 内容: %s", order.id(), s.name(), order.content());
			if (order.submit_time() != null) {
				System.out.printf(", 提交时间: %s", order.submit_time());
			}
			System.out.println();
		}

		if (!hasPending) {
			System.out.println("当前没有待受理的报修单");
			return;
		}

		System.out.print("请输入要派工的报修单号:> ");
		int orderId = scan.nextInt();
		RepairOrder targetOrder = db.repair_order(orderId);

		if (targetOrder == null || targetOrder.status() != RepairStatus.SUBMITTED) {
			System.err.println("无效的单号或该报修单不在待受理状态");
			return;
		}

		System.out.println("可选的维修员:");
		for (int i = 0; i < repairmen.size(); i++) {
			System.out.printf("%d. ID: %d, 姓名: %s\n", i + 1, repairmen.get(i).id(), repairmen.get(i).name());
		}

		System.out.print("请选择维修员编号:> ");
		int choice = scan.nextInt();
		if (choice < 1 || choice > repairmen.size()) {
			System.err.println("无效的选择");
			return;
		}

		Repairman selected = repairmen.get(choice - 1);
		DispatchOrder dispatch = new DispatchOrder(targetOrder.id(), selected.id());
		db.add_dispatch_order(dispatch);
		targetOrder.accept();

		System.out.printf("派工成功！已派工给维修员 %s (ID: %d)，派工单号: %d\n",
			selected.name(), selected.id(), dispatch.id());
	}

	// ==================== 报修单查询功能 ====================
	private static void repair_order_query()
	{
		int opt;
		do {
			System.out.print("报修单查询 (1 查看帮助):> ");
			opt = scan.nextInt();

			if (opt == 1) {
				System.out.println("0 返回上级菜单");
				System.out.println("1 帮助");
				System.out.println("2 按状态查询报修单");
				System.out.println("3 按单号查询报修单");
				System.out.println("4 按学生ID查询报修单");
			} else if (opt == 2) {
				query_repair_orders_by_status();
			} else if (opt == 3) {
				query_repair_order_by_id();
			} else if (opt == 4) {
				query_repair_orders_by_student();
			}
		} while (opt != 0);
	}

	private static void query_repair_orders_by_status()
	{
		System.out.println("请选择状态筛选: 1.草稿 2.待受理 3.已派工");
		int statusChoice = scan.nextInt();

		RepairStatus targetStatus;
		switch (statusChoice) {
			case 1: targetStatus = RepairStatus.UNSUBMITTED; break;
			case 2: targetStatus = RepairStatus.SUBMITTED; break;
			case 3: targetStatus = RepairStatus.ACCEPTED; break;
			default:
				System.err.println("无效选择");
				return;
		}

		Vector<RepairOrder> orders = db.repair_orders();
		Vector<RepairOrder> filteredOrders = new Vector<>();

		// 筛选符合条件的报修单
		for (RepairOrder order : orders) {
			if (order.status() == targetStatus) {
				filteredOrders.add(order);
			}
		}

		// 按时间倒序排序（满足题目要求）
		sortRepairOrdersByTimeDesc(filteredOrders);

		System.out.println("===== 查询结果（按时间倒序）=====");
		if (filteredOrders.isEmpty()) {
			System.out.println("未找到符合条件的报修单");
			return;
		}

		for (RepairOrder order : filteredOrders) {
			Student s = (Student) db.query_user(order.student());
			String statusStr = order.status() == RepairStatus.UNSUBMITTED ? "草稿" :
				(order.status() == RepairStatus.SUBMITTED ? "待受理" : "已派工");
			System.out.printf("单号: %d, 学生: %s, 内容: %s, 状态: %s", order.id(), s.name(), order.content(), statusStr);
			if (order.submit_time() != null) {
				System.out.printf(", 提交时间: %s", order.submit_time());
			}
			System.out.println();
		}
	}

	private static void query_repair_order_by_id()
	{
		System.out.print("请输入报修单号:> ");
		int id = scan.nextInt();
		RepairOrder order = db.repair_order(id);

		if (order == null) {
			System.err.println("未找到该报修单");
			return;
		}

		Student s = (Student) db.query_user(order.student());
		String statusStr = order.status() == RepairStatus.UNSUBMITTED ? "草稿" :
			(order.status() == RepairStatus.SUBMITTED ? "待受理" : "已派工");
		System.out.printf("单号: %d, 学生: %s, 内容: %s, 状态: %s\n",
			order.id(), s.name(), order.content(), statusStr);

		// 显示关联的派工单
		for (DispatchOrder d : db.dispatch_orders()) {
			if (d.repair_order() == order.id()) {
				System.out.printf("派工单号: %d, 维修员ID: %d, 状态: %s\n",
					d.id(), d.repairman(), d.status() == DispatchStatus.PENDING ? "未处理" : "已完成");
				if (d.status() == DispatchStatus.COMPLETED) {
					System.out.printf("  故障分析: %s\n", d.analysis());
					System.out.printf("  维修过程: %s\n", d.process());
					System.out.printf("  维修结果: %s\n", d.result());
				}
			}
		}
	}

	private static void query_repair_orders_by_student()
	{
		System.out.print("请输入学生ID:> ");
		int studentId = scan.nextInt();
		User u = db.query_user(studentId);

		if (u == null || u.user_type() != STUDENT) {
			System.err.println("无效的学生ID");
			return;
		}

		Student s = (Student) u;
		System.out.printf("===== 学生 %s 的报修记录（按时间倒序）=====\n", s.name());

		Vector<RepairOrder> orders = db.repair_orders();
		Vector<RepairOrder> studentOrders = new Vector<>();

		for (RepairOrder order : orders) {
			if (order.student() == studentId) {
				studentOrders.add(order);
			}
		}

		// 按时间倒序排序
		sortRepairOrdersByTimeDesc(studentOrders);

		if (studentOrders.isEmpty()) {
			System.out.println("该学生暂无报修记录");
			return;
		}

		for (RepairOrder order : studentOrders) {
			String statusStr = order.status() == RepairStatus.UNSUBMITTED ? "草稿" :
				(order.status() == RepairStatus.SUBMITTED ? "待受理" : "已派工");
			System.out.printf("单号: %d, 内容: %s, 状态: %s", order.id(), order.content(), statusStr);
			if (order.submit_time() != null) {
				System.out.printf(", 提交时间: %s", order.submit_time());
			}
			System.out.println();
		}
	}

	// ==================== 维修员端功能 ====================
	private static void repairman_login(Repairman r)
	{
		int opt;
		do {
			System.out.print("维修员菜单 (1 查看帮助):> ");
			opt = scan.nextInt();

			if (opt == 1) {
				System.out.println("0 退出登录");
				System.out.println("1 帮助");
				System.out.println("2 查看我的派工单");
				System.out.println("3 填写维修报告");
			} else if (opt == 2) {
				view_my_dispatch_orders(r);
			} else if (opt == 3) {
				fill_repair_report(r);
			}
		} while (opt != 0);
	}

	private static void view_my_dispatch_orders(Repairman r)
	{
		Vector<DispatchOrder> dispatches = db.dispatch_orders();
		boolean found = false;

		System.out.println("===== 我的派工单 =====");
		for (DispatchOrder d : dispatches) {
			if (d.repairman() == r.id()) {
				found = true;
				RepairOrder order = db.repair_order(d.repair_order());
				Student student = (Student) db.query_user(order.student());

				String statusStr = (d.status() == DispatchStatus.PENDING) ? "未处理" : "已完成";
				System.out.printf("派工单号: %d, 报修单号: %d, 状态: %s\n", d.id(), d.repair_order(), statusStr);
				System.out.printf("  报修人: %s, 报修内容: %s\n", student.name(), order.content());

				if (d.status() == DispatchStatus.COMPLETED) {
					System.out.printf("  故障分析: %s\n", d.analysis());
					System.out.printf("  维修过程: %s\n", d.process());
					System.out.printf("  维修结果: %s\n", d.result());
				}
			}
		}
		if (!found) {
			System.out.println("暂无派工单");
		}
	}

	private static void fill_repair_report(Repairman r)
	{
		int dispatchId;
		DispatchOrder dispatch;

		System.out.print("请输入派工单号:> ");
		dispatchId = scan.nextInt();
		dispatch = db.dispatch_order(dispatchId);

		if (dispatch == null || dispatch.repairman() != r.id()) {
			System.err.println("无效的派工单号或无权限操作");
			return;
		}

		if (dispatch.status() != DispatchStatus.PENDING) {
			System.err.println("该派工单已处理完成");
			return;
		}

		System.out.print("请输入故障分析:> ");
		String analysis = scan.next();
		System.out.print("请输入维修过程:> ");
		String process = scan.next();
		System.out.print("请输入维修结果:> ");
		String result = scan.next();

		dispatch.submit(analysis, process, result);
		System.out.println("维修报告已提交，报修单状态已更新为维修结束");
	}
}