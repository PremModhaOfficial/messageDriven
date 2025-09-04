
package com.practice.module1.repreq;

import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZMQ.Socket;

public class Runner
{
	public static void Main(String[] args)
	{


		new Thread(() -> {
			Server.Main(args);
		}).start();
		new Thread(() -> {
			Client.Main(args);
		}).start();

	}

	public static void main(String[] args)
	{
		var context = new ZContext();


		var socket_rep = context.createSocket(SocketType.REP);


		var Socket_req = context.createSocket(SocketType.REQ);


	}
}
