package com.practice.AdvancedPatterns.RouterDealerProxy;

import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZMQ;

class RD
{
	public static void main(String[] args)
	{
		try (var context = new ZContext())
		{
			var router = context.createSocket(SocketType.ROUTER);
			var dealer = context.createSocket(SocketType.DEALER);

			dealer.bind(Constants.BACK_BIND);
			router.bind(Constants.FRONT_BIND);

			ZMQ.proxy(router, dealer, null);

			//
			// var poller = context.createPoller(2);
			//
			// poller.register(router, Poller.POLLIN);
			// poller.register(dealer, Poller.POLLIN);
			//
			//
			// var more = false;
			// byte[] buffer;
			//
			//
			// while (!Thread.currentThread().isInterrupted())
			// {
			// 	poller.poll();
			//
			// 	if (poller.pollin(0))
			// 	{
			// 		while (true)
			// 		{
			// 			buffer = router.recv(0);
			// 			more = router.hasReceiveMore();
			//
			// 			dealer.send(buffer, more ? ZMQ.SNDMORE : 0);
			//
			// 			if (!more) break;
			// 		}
			//
			// 	}
			// 	if (poller.pollin(1))
			// 	{
			// 		while (true)
			// 		{
			// 			buffer = dealer.recv(0);
			// 			more = dealer.hasReceiveMore();
			//
			// 			router.send(buffer, more ? ZMQ.SNDMORE : 0);
			//
			// 			if (!more) break;
			// 		}
			// 	}
			//
			// }
			//
		} catch (Exception exception)
		{
		}

	}
}
