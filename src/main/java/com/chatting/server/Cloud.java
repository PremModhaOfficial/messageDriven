package com.chatting.server;

import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZMQ.Poller;

import org.zeromq.ZMsg;
import zmq.ZMQ;

public class Cloud
{

	public static void main(String[] args)
	{
		try (var ctx = new ZContext())
		{
			var cloud = ctx.createSocket(SocketType.ROUTER);
			cloud.setIdentity("CLOUD".getBytes(ZMQ.CHARSET));


			cloud.bind("tcp://*:5577");
			var poller = ctx.createPoller(1);
			poller.register(cloud, Poller.POLLIN);

			while (!Thread.currentThread().isInterrupted())
			{
				if (poller.poll(1) == -1) break; // inturupted
				if (poller.pollin(0))
				{
					System.out.println("Cloud.main()");
					var forvard = ZMsg.recvMsg(cloud);

					var sender = forvard.unwrap();
					var rec    = forvard.getFirst();
					var msg    = forvard.getLast();
					System.out.println("_____________________-");
					System.out.println(sender);
					System.out.println(rec);
					System.out.println(msg);
					System.out.println("_____________________-");

					forvard.destroy();

					cloud.sendMore(rec.getData());
					cloud.sendMore("");
					cloud.sendMore(sender.getData());
					cloud.sendMore("");
					cloud.send(msg.getData());

				}

			}
		}

	}

}
