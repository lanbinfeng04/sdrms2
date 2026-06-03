package cn.edu.gxnzd;

import java.time.LocalDateTime;

import static cn.edu.gxnzd.DispatchStatus.COMPLETED;
import static cn.edu.gxnzd.DispatchStatus.PENDING;

public class DispatchOrder {
	private static int _next_id = 0;

	private static int next_id()
	{
		return _next_id++;
	}

	private int _id;
	private int _repair_order;
	private int _repairman;
	private LocalDateTime _submit_time;
	private String _analysis;
	private String _process;
	private String _result;
	private DispatchStatus _status;

	public DispatchOrder(int repair_order, int repairman)
	{
		_id = next_id();
		_repair_order = repair_order;
		_repairman = repairman;
		_submit_time = LocalDateTime.now();
		_status = PENDING;
	}

	public int id()
	{
		return _id;
	}

	public int repair_order()
	{
		return _repair_order;
	}

	public int repairman()
	{
		return _repairman;
	}

	public LocalDateTime submit_time()
	{
		return _submit_time;
	}

	public String analysis()
	{
		return _analysis;
	}

	public String process()
	{
		return _process;
	}

	public String result()
	{
		return _result;
	}

	public DispatchStatus status()
	{
		return _status;
	}

	public void submit(String analysis, String process, String result)
	{
		_analysis = analysis;
		_process = process;
		_result = result;
		_status = COMPLETED;
	}
}
