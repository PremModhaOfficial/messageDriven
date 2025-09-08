package com.practice.AdvancedRequestReply.InterBroakerRouting.prototipe;


import java.util.Arrays;
import java.util.Random;

import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZMQ.Poller;

import zmq.ZMQ;

public class StateFlow
{

	public static void main(String[] args)
	{
		if (args.length <= 1) System.exit(-1);

		var self = args[0];

		var other_servers = Arrays.copyOfRange(args, 1, args.length);

		System.out.println("Server name: `%s` with %d peers".formatted(self, other_servers.length));

		var rand = new Random(System.nanoTime());

		try (var ctx = new ZContext())
		{
			var statebe = ctx.createSocket(SocketType.PUB);
			statebe.bind(Const.STATE_IPC.formatted(self));

			var statefe = ctx.createSocket(SocketType.SUB);
			statefe.subscribe(ZMQ.SUBSCRIPTION_ALL);

			for (var server : other_servers)
			{
				var connected = statefe.connect(String.format(Const.STATE_IPC, server));
				System.out.println(
						(connected ? "Connected to %s" : "Problem Connecting to %s").formatted(server)
				);

			}
			var poller = ctx.createPoller(1);

			poller.register(statefe, Poller.POLLIN);

			while (true)
			{
				var rply = poller.poll(1000);
				if (rply == -1) break; // interruped

				if (poller.pollin(0))
				{
					var peer = statefe.recvStr();
					var workers = statefe.recvStr();


					System.out.println(
							String.format("%s - %s workers free <<- %s", peer, workers, self)
					);
				} else
				{
					statebe.sendMore(self);
					statebe.send("" + rand.nextInt(10));
				}

			}
		}

	}
}
