package cn.edu.gxnzd;

import java.util.Scanner;
import java.util.Vector;

import static cn.edu.gxnzd.UserType.*;

/**
 * Hello world!
 */
public class AppOld {
	private static Scanner scan = new Scanner(System.in);

	private static DB db = new DB();

	public static void main(String[] args)
	{
		int opt;

		do {
			System.out.print("main menu (1 for help) :>");
			opt = scan.nextInt();
			if (opt == 1) {
				System.out.println("0 exit");
				System.out.println("1 help");
				System.out.println("2 login");
			} else if (opt == 2) {
				login();
			}
		} while (opt != 0);
	}

	public static void login()
	{
		User u;
		int id;
		String password;

		System.out.print("id: ");
		id = scan.nextInt();
		System.out.print("password: ");
		password = scan.next();

		u = db.login(id, password);
		if (u == null) {
			System.err.println("authentication failed");
		} else {
			if (u.user_type() == STUDENT)
				student_login((Student)u);
			else if (u.user_type() == ADMINISTRATOR)
				administrator_login((Administrator)u);
			else if (u.user_type() == REPAIRMAN)
				repairman_login((Repairman)u);
		}
	}

	private static void student_login(Student s)
	{

	}

	private static void administrator_login(Administrator a)
	{
		int opt;

		do {
			System.out.print("administrator (1 for help):> ");
			opt = scan.nextInt();

			if (opt == 1) {
				System.out.println("0 exit");
				System.out.println("1 help");
				System.out.println("2 student management");
				System.out.println("3 repairman management");
				System.out.println("4 repair order query");
				System.out.println("5 dispatch");
			} else if (opt == 2) {
				student_management_menu();
			} else if (opt == 3) {
				repairman_management_menu();
			} else if (opt == 4) {
				repair_order_query();
			} else if (opt == 5) {

			}
		} while (opt != 0);
	}

	private static void student_management_menu()
	{
		int opt;

		do {
			System.out.print("student management (1 for help):> ");
			opt = scan.nextInt();

			if (opt == 1) {
				System.out.println("0 exit");
				System.out.println("1 help");
				System.out.println("2 add student");
				System.out.println("3 query student");
				System.out.println("4 student id list");
				System.out.println("5 update student password");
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

		System.out.print("name:> ");
		name = scan.next();
		System.out.print("password:> ");
		password = scan.next();
		System.out.print("address:> ");
		address = scan.next();
		System.out.print("phone:> ");
		phone = scan.next();

		s = new Student(name, password, address, phone);
		db.add_user(s);
		System.out.printf("new id: %d\n", s.id());
	}

	private static void query_student()
	{
		int id;
		User res;

		System.out.print("id:> ");
		id = scan.nextInt();

		res = db.query_user(id);
		if (res == null || res.user_type() != STUDENT) {
			System.err.println("invalid id");
		} else {
			Student s = (Student)res;

			System.out.printf("id: %d, name: %s, address: %s, phone: %s\n",
					  s.id(), s.name(), s.address(), s.phone());
		}
	}

	private static void print_student_id_list()
	{
		Vector<User> users = db.users();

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

		System.out.print("id:> ");
		id = scan.nextInt();

		res = db.query_user(id);
		if (res == null || res.user_type() != STUDENT) {
			System.err.println("invalid id");
			return;
		}

		s = (Student)res;
		System.out.print("password:> ");
		password = scan.next();
		s.password(password);
	}

	private static void repairman_management_menu()
	{
		int opt;

		do {
			System.out.print("repairman management (1 for help):> ");
			opt = scan.nextInt();

			if (opt == 1) {
				System.out.println("0 exit");
				System.out.println("1 help");
				System.out.println("2 add repairman");
				System.out.println("3 query repairman");
				System.out.println("4 repairman id list");
				System.out.println("5 update repairman password");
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

		System.out.print("name:> ");
		name = scan.next();
		System.out.print("password:> ");
		password = scan.next();

		r = new Repairman(name, password);
		db.add_user(r);
		System.out.printf("new id: %d\n", r.id());
	}

	private static void query_repairman()
	{
		User res;
		int id;

		System.out.print("id:> ");
		id = scan.nextInt();
		res = db.query_user(id);

		if (res == null || res.user_type() != REPAIRMAN) {
			System.err.println("invalid id");
		} else {
			Repairman r = (Repairman)res;

			System.out.printf("id: %d, name: %d\n", r.id(), r.name());
		}
	}

	private static void print_repairman_id_list()
	{
		Vector<User> users = db.users();

		for (User u : users)
			if (u.user_type() == REPAIRMAN)
				System.out.println(u.id());
	}

	private static void update_repairman_password()
	{
		int id;
		User res;

		System.out.print("id:> ");
		id = scan.nextInt();

		res = db.query_user(id);
		if (res == null || res.user_type() == REPAIRMAN) {
			System.err.println("invalid id");
		} else {
			Repairman r = (Repairman)res;
			String password;

			System.out.print("password:> ");
			password = scan.next();

			r.password(password);
		}
	}

	private static void repair_order_query()
	{
		int opt;

		do {
			System.out.print("repair order query (1 for help):> ");
			opt = scan.nextInt();

			if (opt == 1) {
				System.out.println("0 exit");
				System.out.println("1 help");
				System.out.println("2 query");
			}
		} while (opt != 0);
	}

	private static void repairman_login(Repairman r)
	{

	}
}
