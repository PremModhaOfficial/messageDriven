
package com.practice.module1.repreq;

import org.zeromq.SocketType;
import com.practice.zeroUtil.ZCtx;

public class Client
{

	public static void Main(String[] args)
	{
		System.out.println("Client.main() start");
		try (var z = new ZCtx())
		{
			var req = z.sock(SocketType.REQ);
			req.connect("tcp://localhost:5555");
			req.send("PING");
			System.out.println(req.recvStr());


		} catch (Exception exception)
		{
			exception.printStackTrace();
		}

		System.out.println("Client.main() end");

	}

}
