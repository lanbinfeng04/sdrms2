package cn.edu.gxnzd;

import java.time.LocalDateTime;

import static cn.edu.gxnzd.RepairStatus.*;

public class RepairOrder {
	private static int _next_id = 0;

	private static int next_id()
	{
		return _next_id++;
	}

	private int _id;
	private int _student;
	private String _content;
	private RepairStatus _status;
	private LocalDateTime _submit_time;

	// student = student::id()
	public RepairOrder(int student)
	{
		_id = next_id();
		_student = student;
		_status = UNSUBMITTED;
	}

	public int id()
	{
		return _id;
	}

	public int student()
	{
		return _student;
	}

	public void update(String content)
	{
		_content = content;
	}

	public String content()
	{
		return _content;
	}

	public void submit()
	{
		_submit_time = LocalDateTime.now();
		_status = SUBMITTED;
	}

	public void accept()
	{
		_status = ACCEPTED;
	}

	public RepairStatus status()
	{
		return _status;
	}

	public LocalDateTime submit_time()
	{
		return _submit_time;
	}
}
