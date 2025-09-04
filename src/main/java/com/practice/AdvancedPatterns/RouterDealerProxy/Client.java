package com.practice.AdvancedPatterns.RouterDealerProxy;

import org.zeromq.SocketType;
import org.zeromq.ZContext;


class Client
{
	public static void main(String[] args)
	{

		try (var context = new ZContext())
		{
			var req = context.createSocket(SocketType.REQ);
			req.connect(Constants.FRONT_CONN);
			System.out.println("Client:%s".formatted(Constants.FRONT_CONN));


			for (int requestNumber = 0; requestNumber < 100; requestNumber++)
			{
				req.send("Hello", 0);
				var reply = req.recvStr(0);
				System.out.println("Recieved reply `%s`".formatted(reply));
			}

		} catch (Exception exception)
		{
		}

	}
}
