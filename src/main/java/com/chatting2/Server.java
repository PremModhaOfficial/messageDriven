
package com.chatting2;

import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZMsg;

public class Server
{

	public static void main(String[] args) throws InterruptedException
	{
		try (var ctx = new ZContext())
		{

			var backend = ctx.createSocket(SocketType.ROUTER);
			backend.bind("tcp://*:6060");


			while (true)
			{
				var msg = ZMsg.recvMsg(backend);

				System.out.println(msg);
				System.out.println();

				var reply = swapEnvolopes(msg);

				System.out.println(reply);
				System.out.println();

				reply.send(backend);

				Thread.sleep(100);
			}

		}
	}

	private static ZMsg swapEnvolopes(ZMsg msg)
	{
		var sender   = msg.unwrap();
		var receiver = msg.unwrap();

		msg.wrap(sender);
		msg.wrap(receiver);

		return msg;

	}

}
