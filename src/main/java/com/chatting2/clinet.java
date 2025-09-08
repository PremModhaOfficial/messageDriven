
package com.chatting2;

import java.util.Scanner;

import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZMsg;

import zmq.ZMQ;


public class clinet
{
	final private static byte[]  ident   = "clietnt-%s".formatted(System.nanoTime()).getBytes(ZMQ.CHARSET);
	final private static Scanner SCANNER = new Scanner(System.in);

	public static void main(String[] args)
	{
		try (var ctx = new ZContext())
		{
			var front = ctx.createSocket(SocketType.DEALER);
			front.setIdentity(getLine("Enter Your Name: "));
			front.connect("tcp://localhost:6060");

			var i = 0;
			while (i++ < 5)
			{
				System.out.println("clinet.main()");
				front.sendMore("");
				front.sendMore(getLine("To: "));
				front.sendMore("");
				front.send(getLine("Message: "));

				msg_writer.write(ZMsg.recvMsg(front, true));

			}


		}
	}


	private static byte[] getLine(String prompt)
	{
		System.out.print(prompt);
		return getLine();
	}

	private static byte[] getLine()
	{
		return SCANNER.nextLine().strip().getBytes(ZMQ.CHARSET);
	}


	private static class msg_writer
	{

		public static void write(ZMsg msg)
		{
			if (msg == null) return;
			System.out.println(msg.getLast());
		}
	}
}
