package com.practice.AdvancedPatterns.RouterDealerProxy;

import org.zeromq.SocketType;
import org.zeromq.ZContext;

class Server
{
	public static void main(String[] args)
	{
		try (var context = new ZContext())
		{
			var responder = context.createSocket(SocketType.REP);
			responder.connect(Constants.BACK_CONN);
			System.out.println("responder:%s".formatted(Constants.BACK_CONN));

			while (!Thread.currentThread().isInterrupted())
			{

				System.out.println("Recived request `%s`".formatted(responder.recvStr(0)));
				Thread.sleep(1000);
				responder.send("HA HA WORKED");
			}

		} catch (Exception exception)
		{
		}

	}
}
