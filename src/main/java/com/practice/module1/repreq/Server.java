
package com.practice.module1.repreq;

import org.zeromq.SocketType;
import com.practice.zeroUtil.ZCtx;

public class Server
{

	public static void Main(String[] args)
	{
		System.out.println("Server.main() start");
		try (var z = new ZCtx())
		{
			var rep = z.sock(SocketType.REP);
			rep.bind("tcp://*:5555");
			while (!Thread.currentThread().isInterrupted())
			{
				var req = rep.recvStr();
				rep.send("OK: %s".formatted(req));
			}

		} catch (Exception exception)
		{
			exception.printStackTrace();
		}

		System.out.println("Server.main() end");

	}

}
