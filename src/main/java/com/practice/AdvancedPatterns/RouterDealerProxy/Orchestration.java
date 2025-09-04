package com.practice.AdvancedPatterns.RouterDealerProxy;

public class Orchestration
{
	private static final int NUM_CLIENTS = 3;
	private static final int NUM_SERVERS = 3;

	public static void main(String[] args)
	{
		var num_servers = 0;
		while (NUM_SERVERS > num_servers++)
			new Thread(() -> Server.main(args)).start();

		new Thread(() -> RD.main(args)).start();

		var num_clients = 0;
		while (NUM_CLIENTS > num_clients++)
			new Thread(() -> Client.main(args)).start();

	}

}
