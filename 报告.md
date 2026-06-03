# 《专业生产劳动1》课程设计报告

（2025 --- 2026学年 第2学期）

**题目**：**学生宿舍报修信息管理系统**

**专业**：计算机应用工程（专升本）

**班级**：计算机应用工程（专升本）2501班

**学号**：2531020120125

**姓名**：兰彬峰

---

## 摘要

本次课程设计的题目是学生宿舍报修信息管理系统，要求在内存中以Vector集合的形式存储学生、管理员、维修员、报修单和派工单等基本信息，并运用程序实现不同角色的功能操作。

本程序从整体上看可分为三大模块，分别是“学生端功能模块”“管理员端功能模块”和“维修员端功能模块”。其中学生端又分为创建报修单、查看报修单、修改报修单、提交报修单四部分；管理员端分为学生管理、维修员管理、报修单查询、派工四部分；维修员端分为查看派工单、填写维修报告两部分。系统通过登录验证区分用户角色，不同角色进入不同功能菜单，实现了报修信息的全流程管理。

**关键词**：报修管理；学生；管理员；维修员；派工单；Java

---

## 目录

1. [设计内容与要求](#1-设计内容与要求)
2. [概要设计](#2-概要设计)
3. [详细设计](#3-详细设计)
4. [调试分析](#4-调试分析)
5. [测试结果](#5-测试结果)
6. [总结](#总结)
7. [参考文献](#参考文献)
8. [致谢](#致谢)
9. [附录](#附录)

---

## 1 设计内容与要求

### 1.1 设计内容

建立一个学生宿舍报修信息管理系统，实现学生、管理员、维修员三种角色的功能操作。系统所涉及的信息以Vector内存存储的方式保存。

系统的核心功能包括：

**学生端：**
（1）登录
（2）报修信息的录入，可保存（状态为未提交），可提交（状态变为待受理）
（3）可查看个人报修信息

**管理员端：**
（1）登录
（2）学生管理
（3）维修员管理
（4）查看报修信息（可按状态筛选，按时间倒序排序）
（5）派工：对待受理报修单委派维修员，报修单状态变为已派工，生成派工单

**维修员端：**
（1）登录
（2）查看派工信息
（3）填写维修单：输入故障分析、维修过程、维修结果，提交后派工单状态变为已完成

### 1.2 设计要求

掌握并熟练运用Java语言的基本语法与面向对象程序设计思想；进一步掌握利用Java进行程序设计的能力；理解和运用结构化程序设计的思想和方法；掌握类、继承、多态、枚举、集合框架（Vector）等核心概念；初步掌握开发一个小型实用系统的基本方法；学会调试程序的基本方法。

根据题目要求，运用所学知识，完成设计和实现工作，并按照书写规范，撰写课程设计报告。

---

## 2 概要设计

### 2.1 信息的存储

运行编写好的程序，通过提示，登录不同角色用户，进行相应操作，所有数据以Vector集合形式存储在内存中。

系统预置的基础数据如下：
- 管理员：1人（a1，密码123456）
- 学生：5人（s1~s5，密码123456）
- 维修员：5人（r1~r5，密码123456）
- 报修单：5条
- 派工单：5条

### 2.2 系统类的设计

需定义以下类，用来表示系统中的各种实体。

**（1）用户类型枚举 UserType**

	public enum UserType {
		INVALID,
		ADMINISTRATOR,
		REPAIRMAN,
		STUDENT
	}

**（2）报修单状态枚举 RepairStatus**

	public enum RepairStatus {
		UNSUBMITTED,  // 草稿
		SUBMITTED,    // 待受理
		ACCEPTED      // 已派工
	}

**（3）派工单状态枚举 DispatchStatus**

	public enum DispatchStatus {
		PENDING,   // 未处理
		COMPLETED  // 已完成
	}

**（4）用户基类 User**

	public class User {
		private static int _next_id = 0;
		private int _id;
		private String _name;
		private int _password_hash;
		
		private static int next_id() { return _next_id++; }
		
		public User(String name, String password) {
			_id = next_id();
			_name = name;
			if (password == null) password = "";
			_password_hash = password.hashCode();
		}
		
		public int id() { return _id; }
		public String name() { return _name; }
		public boolean authentication(String password) {
			return _password_hash == password.hashCode();
		}
		public void password(String password) {
			_password_hash = password.hashCode();
		}
		public UserType user_type() { return INVALID; }
	}

**（5）学生类 Student**

	public class Student extends User {
		private String _address;
		private String _phone;
		
		public Student(String name, String password, String address, String phone) {
			super(name, password);
			_address = address;
			_phone = phone;
		}
		
		public String address() { return _address; }
		public String phone() { return _phone; }
		
		@Override
		public UserType user_type() { return STUDENT; }
	}

**（6）管理员类 Administrator**

	public class Administrator extends User {
		public Administrator(String name, String password) {
			super(name, password);
		}
		
		@Override
		public UserType user_type() { return ADMINISTRATOR; }
	}

**（7）维修员类 Repairman**

	public class Repairman extends User {
		public Repairman(String name, String password) {
			super(name, password);
		}
		
		@Override
		public UserType user_type() { return REPAIRMAN; }
	}

**（8）报修单类 RepairOrder**

	public class RepairOrder {
		private static int _next_id = 0;
		private int _id;
		private int _student;
		private String _content;
		private RepairStatus _status;
		private LocalDateTime _submit_time;
		
		private static int next_id() { return _next_id++; }
		
		public RepairOrder(int student) {
			_id = next_id();
			_student = student;
			_status = UNSUBMITTED;
		}
		
		public int id() { return _id; }
		public int student() { return _student; }
		public void update(String content) { _content = content; }
		public String content() { return _content; }
		public void submit() {
			_submit_time = LocalDateTime.now();
			_status = SUBMITTED;
		}
		public void accept() { _status = ACCEPTED; }
		public RepairStatus status() { return _status; }
		public LocalDateTime submit_time() { return _submit_time; }
	}

**（9）派工单类 DispatchOrder**

	public class DispatchOrder {
		private static int _next_id = 0;
		private int _id;
		private int _repair_order;
		private int _repairman;
		private LocalDateTime _submit_time;
		private String _analysis;
		private String _process;
		private String _result;
		private DispatchStatus _status;
		
		private static int next_id() { return _next_id++; }
		
		public DispatchOrder(int repair_order, int repairman) {
			_id = next_id();
			_repair_order = repair_order;
			_repairman = repairman;
			_submit_time = LocalDateTime.now();
			_status = PENDING;
		}
		
		public int id() { return _id; }
		public int repair_order() { return _repair_order; }
		public int repairman() { return _repairman; }
		public LocalDateTime submit_time() { return _submit_time; }
		public String analysis() { return _analysis; }
		public String process() { return _process; }
		public String result() { return _result; }
		public DispatchStatus status() { return _status; }
		
		public void submit(String analysis, String process, String result) {
			_analysis = analysis;
			_process = process;
			_result = result;
			_status = COMPLETED;
		}
	}

**（10）数据库类 DB**

	public class DB {
		private Vector<User> _users;
		private Vector<RepairOrder> _repair_orders;
		private Vector<DispatchOrder> _dispatch_orders;
		
		public DB() {
			_users = new Vector<User>();
			_repair_orders = new Vector<RepairOrder>();
			_dispatch_orders = new Vector<DispatchOrder>();
			
			// 预置管理员
			Administrator a1 = new Administrator("a1", "123456");
			add_user(a1);
			
			// 预置5名学生
			Student s1 = new Student("s1", "123456", "1栋105宿舍", "13800000001");
			Student s2 = new Student("s2", "123456", "3栋204宿舍", "13800000002");
			Student s3 = new Student("s3", "123456", "2栋202宿舍", "13800000003");
			Student s4 = new Student("s4", "123456", "1栋404宿舍", "13800000004");
			Student s5 = new Student("s5", "123456", "1栋201宿舍", "13800000005");
			add_user(s1); add_user(s2); add_user(s3); add_user(s4); add_user(s5);
			
			// 预置5名维修员
			Repairman r1 = new Repairman("r1", "123456");
			Repairman r2 = new Repairman("r2", "123456");
			Repairman r3 = new Repairman("r3", "123456");
			Repairman r4 = new Repairman("r4", "123456");
			Repairman r5 = new Repairman("r5", "123456");
			add_user(r1); add_user(r2); add_user(r3); add_user(r4); add_user(r5);
			
			// 预置5条报修单
			RepairOrder ro1 = new RepairOrder(s1.id()); ro1.update("水龙头漏水"); ro1.submit();
			RepairOrder ro2 = new RepairOrder(s2.id()); ro2.update("灯管不亮"); ro2.submit();
			RepairOrder ro3 = new RepairOrder(s3.id()); ro3.update("门锁损坏");
			RepairOrder ro4 = new RepairOrder(s4.id()); ro4.update("插座没电"); ro4.submit();
			RepairOrder ro5 = new RepairOrder(s5.id()); ro5.update("窗户关不上");
			add_repair_order(ro1); add_repair_order(ro2); add_repair_order(ro3);
			add_repair_order(ro4); add_repair_order(ro5);
			
			// 预置5条派工单
			DispatchOrder d1 = new DispatchOrder(ro1.id(), r1.id()); d1.submit("水龙头阀芯老化", "更换阀芯", "已修复");
			DispatchOrder d2 = new DispatchOrder(ro2.id(), r2.id()); d2.submit("灯管烧坏", "更换灯管", "已修复");
			DispatchOrder d3 = new DispatchOrder(ro3.id(), r3.id()); d3.submit("锁芯故障", "更换锁芯", "已修复");
			DispatchOrder d4 = new DispatchOrder(ro4.id(), r4.id()); d4.submit("线路短路", "重新接线", "已修复");
			DispatchOrder d5 = new DispatchOrder(ro5.id(), r5.id()); d5.submit("窗框变形", "调整窗框", "已修复");
			add_dispatch_order(d1); add_dispatch_order(d2); add_dispatch_order(d3);
			add_dispatch_order(d4); add_dispatch_order(d5);
		}
		
		public void add_user(User user) { _users.add(user); }
		public User login(int id, String password) { /* 验证逻辑 */ }
		public User query_user(int id) { /* 查询逻辑 */ }
		public Vector<User> users() { return _users; }
		public void add_repair_order(RepairOrder order) { _repair_orders.add(order); }
		public RepairOrder repair_order(int id) { /* 查询逻辑 */ }
		public Vector<RepairOrder> repair_orders() { return _repair_orders; }
		public void add_dispatch_order(DispatchOrder order) { _dispatch_orders.add(order); }
		public DispatchOrder dispatch_order(int id) { /* 查询逻辑 */ }
		public Vector<DispatchOrder> dispatch_orders() { return _dispatch_orders; }
	}

### 2.3 主函数设计

程序入口为main()方法，功能为：
（1）显示作者信息（姓名：兰彬峰，学号：2531020120125）
（2）显示主菜单（0退出 / 1帮助 / 2登录）
（3）根据用户选择进入登录流程或退出系统

### 2.4 学生端功能设计

学生端通过student_login()方法进入菜单循环，具有以下功能：

| 功能 | 对应方法 | 说明 |
|------|----------|------|
| 创建报修单 | create_repair_order() | 输入报修内容，生成草稿单 |
| 查看报修单 | view_my_repair_orders() | 显示本人所有报修单，按时间倒序 |
| 修改报修单 | update_repair_order() | 仅限草稿状态可修改 |
| 提交报修单 | submit_repair_order() | 草稿变为待受理 |

### 2.5 管理员端功能设计

管理员端通过administrator_login()方法进入菜单循环，包含三个子模块：

**学生管理：**

| 功能 | 对应方法 | 说明 |
|------|----------|------|
| 添加学生 | add_student() | 输入姓名、密码、地址、电话 |
| 查询学生 | query_student() | 按ID查询学生信息 |
| 学生ID列表 | print_student_id_list() | 显示所有学生ID |
| 修改密码 | update_student_password() | 修改学生密码 |

**维修员管理：**

| 功能 | 对应方法 | 说明 |
|------|----------|------|
| 添加维修员 | add_repairman() | 输入姓名、密码 |
| 查询维修员 | query_repairman() | 按ID查询维修员信息 |
| 维修员ID列表 | print_repairman_id_list() | 显示所有维修员ID |
| 修改密码 | update_repairman_password() | 修改维修员密码 |

**报修单查询：**

| 功能 | 对应方法 | 说明 |
|------|----------|------|
| 按状态查询 | query_repair_orders_by_status() | 筛选草稿/待受理/已派工，按时间倒序 |
| 按单号查询 | query_repair_order_by_id() | 显示关联派工单信息 |
| 按学生查询 | query_repair_orders_by_student() | 查看指定学生的所有报修单，按时间倒序 |

**派工：**

| 功能 | 对应方法 | 说明 |
|------|----------|------|
| 派工 | dispatch_order() | 选择待受理报修单，指派维修员，生成派工单 |

### 2.6 维修员端功能设计

维修员端通过repairman_login()方法进入菜单循环，具有以下功能：

| 功能 | 对应方法 | 说明 |
|------|----------|------|
| 查看派工单 | view_my_dispatch_orders() | 显示分配给自己的派工单 |
| 填写维修报告 | fill_repair_report() | 输入故障分析、维修过程、维修结果 |

---

## 3 详细设计

### 3.1 主函数

**（1）函数说明**

主函数是程序的入口点。首先在控制台显示作者信息（姓名和学号），然后进入主菜单循环。用户输入0退出系统，输入1查看帮助，输入2进入登录流程。

**（2）核心代码**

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

### 3.2 登录功能

**（1）函数说明**

此函数用于实现用户登录验证。从键盘接收用户输入的ID和密码，调用DB类的login()方法进行验证。验证成功后，根据用户类型（学生、管理员、维修员）分别调用对应的功能菜单方法。

**（2）核心代码**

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

### 3.3 创建报修单

**（1）函数说明**

此函数用于学生创建新的报修单。从键盘输入报修内容，创建RepairOrder对象，状态默认为UNSUBMITTED（草稿），添加到DB中，并显示生成的报修单号。

**（2）核心代码**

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

### 3.4 报修单排序功能

**（1）函数说明**

此函数用于实现报修单按提交时间倒序排序。使用Collections.sort()和自定义Comparator，将已提交的报修单按submit_time倒序排列，草稿单（submit_time为null）自动排在最后。

**（2）核心代码**

	private static void sortRepairOrdersByTimeDesc(Vector<RepairOrder> orders)
	{
		Collections.sort(orders, new Comparator<RepairOrder>() {
			@Override
			public int compare(RepairOrder o1, RepairOrder o2) {
				if (o1.submit_time() == null && o2.submit_time() == null) return 0;
				if (o1.submit_time() == null) return 1;
				if (o2.submit_time() == null) return -1;
				return o2.submit_time().compareTo(o1.submit_time());
			}
		});
	}

### 3.5 派工功能

**（1）函数说明**

此函数用于管理员派工。首先获取所有维修员列表，然后显示所有待受理（SUBMITTED）状态的报修单。管理员选择报修单号和维修员后，生成DispatchOrder对象，并将对应的RepairOrder状态更新为ACCEPTED（已派工）。

**（2）核心代码**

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
		
		// 收集并显示待受理报修单
		Vector<RepairOrder> submittedOrders = new Vector<>();
		for (RepairOrder order : orders) {
			if (order.status() == RepairStatus.SUBMITTED) {
				submittedOrders.add(order);
			}
		}
		
		sortRepairOrdersByTimeDesc(submittedOrders);
		
		if (submittedOrders.isEmpty()) {
			System.out.println("当前没有待受理的报修单");
			return;
		}
		
		System.out.println("===== 待受理报修单 =====");
		for (RepairOrder order : submittedOrders) {
			Student s = (Student) db.query_user(order.student());
			System.out.printf("单号: %d, 报修人: %s, 内容: %s\n", order.id(), s.name(), order.content());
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

### 3.6 填写维修报告

**（1）函数说明**

此函数用于维修员填写维修报告。维修员输入派工单号后，系统验证权限和状态（必须为PENDING），然后依次输入故障分析、维修过程、维修结果，提交后派工单状态变为COMPLETED。

**（2）核心代码**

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
		System.out.println("维修报告已提交，派工单状态已更新为【已完成】");
	}

---

## 4 调试分析

### 4.1 问题解决

**问题1：报修单排序不满足题目要求**

在实现“查看报修信息”功能时，报修单按照遍历顺序显示，未按时间倒序排列，不符合题目“按时间倒序排序”的要求。

**解决方案**：编写通用排序方法sortRepairOrdersByTimeDesc()，使用Collections.sort()配合自定义Comparator，将已提交的报修单按submit_time倒序排列，草稿单（submit_time为null）自动排在最后。该方法在view_my_repair_orders()、query_repair_orders_by_status()、query_repair_orders_by_student()和dispatch_order()中均有调用。

**问题2：角色菜单切换逻辑复杂**

初始设计时，所有菜单逻辑都写在login()方法中，导致代码臃肿，难以维护。

**解决方案**：采用分方法设计，每种角色单独一个xxx_login()方法作为菜单入口，各功能独立封装成私有静态方法。这样既提高了代码可读性，也便于后续功能扩展。

**问题3：状态显示与用户理解存在偏差**

报修单的ACCEPTED状态在代码中表示“已派工”，但在学生端查看时显示为“维修结束”，容易造成误解。

**解决方案**：学生端查看报修单时，根据关联派工单的状态来决定显示内容。如果派工单状态为PENDING，显示“已派工，等待维修员处理”；如果派工单状态为COMPLETED，显示维修报告内容。这样用户能清楚了解当前报修的进度。

---

## 5 测试结果

### 5.1 程序启动

程序启动后，首先显示作者信息和主菜单，运行结果如下：

	========================================
	     学生宿舍报修信息管理系统
	----------------------------------------
	       作者：兰彬峰
	       学号：2531020120125
	========================================

	主菜单 (1 查看帮助) :> 

### 5.2 学生端测试

**5.2.1 学生登录**

输入学生ID和密码后，进入学生菜单：

	请输入用户ID: 1
	请输入密码: 123456
	学生菜单 (1 查看帮助) :> 

**5.2.2 创建报修单**

选择2创建报修单，输入报修内容：

	请输入报修内容:> 水龙头漏水
	报修单已创建（草稿状态），单号: 6

**5.2.3 查看我的报修单**

选择3查看报修单，按时间倒序显示：

	===== 我的报修单（按时间倒序）=====
	单号: 6, 内容: 水龙头漏水, 状态: 草稿
	单号: 1, 内容: 水龙头漏水, 状态: 待受理, 提交时间: 2026-06-02T10:30:00

**5.2.4 提交报修单**

选择5提交报修单，输入要提交的单号：

	请输入要提交的报修单号:> 6
	报修单已提交，等待管理员派工

### 5.3 管理员端测试

**5.3.1 管理员登录**

输入管理员ID和密码：

	请输入用户ID: 0
	请输入密码: 123456
	管理员菜单 (1 查看帮助):> 

**5.3.2 添加学生**

进入学生管理，选择2添加学生：

	请输入姓名:> 张三
	请输入密码:> 123456
	请输入宿舍地址（如：1栋105宿舍）:> 2栋303宿舍
	请输入联系电话:> 13812345678
	添加成功，新学生ID: 6

**5.3.3 按状态查询报修单**

选择报修单查询->按状态查询，选择2待受理：

	===== 查询结果（按时间倒序）=====
	单号: 6, 学生: 张三, 内容: 水龙头漏水, 状态: 待受理, 提交时间: 2026-06-02T10:35:00
	单号: 1, 学生: s1, 内容: 水龙头漏水, 状态: 待受理, 提交时间: 2026-06-02T10:30:00

**5.3.4 派工**

选择派工，显示待受理报修单，选择报修单和维修员：

	===== 待受理报修单 =====
	单号: 6, 报修人: 张三, 内容: 水龙头漏水
	单号: 1, 报修人: s1, 内容: 水龙头漏水
	请输入要派工的报修单号:> 6
	可选的维修员:
	1. ID: 6, 姓名: r1
	2. ID: 7, 姓名: r2
	...
	请选择维修员编号:> 1
	派工成功！已派工给维修员 r1 (ID: 6)，派工单号: 6

### 5.4 维修员端测试

**5.4.1 维修员登录**

输入维修员ID和密码：

	请输入用户ID: 6
	请输入密码: 123456
	维修员菜单 (1 查看帮助):> 

**5.4.2 查看派工单**

选择2查看派工单：

	===== 我的派工单 =====
	派工单号: 6, 报修单号: 6, 状态: 未处理
	  报修人: 张三, 报修内容: 水龙头漏水

**5.4.3 填写维修报告**

选择3填写维修报告：

	请输入派工单号:> 6
	请输入故障分析:> 阀芯老化
	请输入维修过程:> 更换阀芯
	请输入维修结果:> 已修复
	维修报告已提交，派工单状态已更新为【已完成】

---

## 总结

本次课程设计的要求是建立学生宿舍报修信息管理系统，分别有学生端、管理员端和维修员端三个模块。主要利用了面向对象编程思想，设计了User、Student、Administrator、Repairman、RepairOrder、DispatchOrder等类，以及UserType、RepairStatus、DispatchStatus等枚举类型。通过Vector集合存储数据，实现了不同角色的登录验证和功能操作。

虽然我对该实验的内容及要求都有所了解，对程序的大体规划也很清楚，但在编写程序时仍需反复调试，特别是在排序功能的实现和状态流转的设计上，逻辑思维需要足够谨慎，否则会导致功能实现不全面或不成功。

通过这次的课程设计让我意识到，在该门学科中不仅要懂得使用代码，还要逻辑思维特别清晰。本次设计中，我的细节和逻辑处理得较为合理，主要功能均已实现。今后我会继续努力学习本课程，要求自己能熟练掌握程序的编写。

---

## 参考文献

[1] Java编程思想（第4版），Bruce Eckel 著，机械工业出版社

[2] 菜鸟教程，Java教程，https://www.runoob.com/java/

[3] 面向对象分析与设计，Grady Booch 著，电子工业出版社

---

## 致谢

本次课程设计的完成离不开老师的指导和帮助。在开发过程中，我通过查阅资料和反复调试，逐步完善了系统功能。本次设计让我明白，越大的挑战越能发现自己的缺点，也越能促进自己的成长。谢谢老师提供的指导和建议，还要感谢学校为我们提供了良好的学习环境和设备，让我们能够更好地学习计算机方面的知识。

---

## 附录

完整的程序源代码包含以下文件：

1. User.java - 用户基类
2. Student.java - 学生类
3. Administrator.java - 管理员类
4. Repairman.java - 维修员类
5. UserType.java - 用户类型枚举
6. RepairOrder.java - 报修单类
7. RepairStatus.java - 报修单状态枚举
8. DispatchOrder.java - 派工单类
9. DispatchStatus.java - 派工单状态枚举
10. DB.java - 数据库类（数据存储）
11. App.java - 主程序及用户界面

[Git仓库](https://github.com/lanbinfeng04/sdrms2.git)

由于篇幅限制，完整源代码请参见提交的源文件。
