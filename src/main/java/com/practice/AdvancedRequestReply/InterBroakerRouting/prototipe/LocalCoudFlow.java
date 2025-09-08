package com.practice.AdvancedRequestReply.InterBroakerRouting.prototipe;

import java.io.IOException;
import java.lang.annotation.ElementType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZFrame;
import org.zeromq.ZMsg;
import org.zeromq.ZMQ.Poller;

import com.practice.parallelPipeline.worker;
import com.practice.zeroUtil.Constants;

import zmq.ZMQ;

public class LocalCoudFlow
{
	private static final int NBR_WORKERS = 10;
	private static final int NBR_CLIENTS = 10;
	private static final String WORKERS_RDY = "\001";

	private static String self;

	private static class client_task extends Thread
	{
		@Override
		public void run()
		{

			try (var ctx = new ZContext())
			{
				var client = ctx.createSocket(SocketType.REQ);
				client.connect(Const.LOCAL_FE_IPC.formatted(self));

				while (true)
				{
					client.send("HI");

					var reply = client.recvStr();

					if (reply == null) break;

					try
					{
						Thread.sleep(1000);
					} catch (InterruptedException exception)
					{
						exception.printStackTrace();
					}
				}

			}
		}
	}

	private static class worker_task extends Thread
	{
		@Override
		public void run()
		{
			try (var ctx = new ZContext())
			{
				var worker = ctx.createSocket(SocketType.REQ);
				worker.connect(Const.LOCAL_BE_IPC.formatted(self));

				var frame = new ZFrame(WORKERS_RDY);
				frame.send(worker, 0);

				while (true)
				{
					var msg = ZMsg.recvMsg(worker);

					if (msg == null) break; // Interrupted

					msg.getLast().print("Worker: ");
					msg.getLast().reset("OK");

					msg.send(worker);

				}
			}
		}

	}

	public static void main(String[] args)
	{
		if (args.length < 1)
		{
			System.out.println("More Args Needed");
			System.exit(1);
		}

		self = args[0];
		System.out.println("Startinf %s".formatted(self));
		var rand = new Random(System.nanoTime());

		try (var ctx = new ZContext())
		{
			var cloudfe = ctx.createSocket(SocketType.ROUTER);
			cloudfe.setIdentity(self.getBytes(ZMQ.CHARSET));
			cloudfe.bind(Const.CLOUD_IPC.formatted(self));


			var cloudbe = ctx.createSocket(SocketType.ROUTER);
			cloudbe.setIdentity(self.getBytes(ZMQ.CHARSET));

			for (String peer : Arrays.copyOfRange(args, 1, args.length))
			{
				System.out.println("Connecting to the peer: `%s`".formatted(peer));
				cloudbe.connect(Const.CLOUD_IPC.formatted(peer));
			}

			var localfe = ctx.createSocket(SocketType.ROUTER);
			localfe.bind(Const.LOCAL_FE_IPC.formatted(self));


			var localbe = ctx.createSocket(SocketType.ROUTER);
			localbe.bind(Const.LOCAL_BE_IPC.formatted(self));

			System.out.println("Enter To Start");
			try
			{
				System.in.read();
			} catch (IOException exception)
			{
				exception.printStackTrace();
			}

			for (int i = 0; i < NBR_WORKERS; i++) new worker_task().start();
			for (int i = 0; i < NBR_CLIENTS; i++) new client_task().start();

			var capacity = 0;
			var workers = new ArrayList<ZFrame>();

			var backends = ctx.createPoller(2);
			backends.register(localbe, Poller.POLLIN);
			backends.register(cloudbe, Poller.POLLIN);

			var frontends = ctx.createPoller(2);
			frontends.register(localfe, Poller.POLLIN);
			frontends.register(cloudfe, Poller.POLLIN);

			while (true)
			{
				var reply = backends.poll(capacity > 0 ? 1000 : -1);
				if (reply == -1) break; // Interrupted

				ZMsg msg = null;
				if (backends.pollin(0))
				{
					msg = ZMsg.recvMsg(localbe);
					if (msg == null) break;

					var address = msg.unwrap();
					workers.add(address);
					capacity++;

					var frame = msg.getFirst();
					var frameData = new String(frame.getData(), ZMQ.CHARSET);

					if (frameData.equals(WORKERS_RDY))
					{
						msg.destroy();
						msg = null;
					}
				} else if (backends.pollin(1))
				{
					msg = ZMsg.recvMsg(cloudbe);
					if (msg == null) break; // Interrupted

					var address = msg.unwrap();
					address.destroy();

				}
				for (int i = 1; i < args.length && msg != null; i++)
				{
					var data = msg.getFirst().getData();
					if (args[i].equals(new String(data, ZMQ.CHARSET)))
					{
						msg.send(cloudfe);
						msg = null;
					}
				}

				if (msg != null) msg.send(localfe);

				while (capacity > 0)
				{
					var rc = frontends.poll();
					assert (rc >= 0);

					var routabel = 0;

					if (frontends.pollin(1))
					{
						msg = ZMsg.recvMsg(cloudfe);
						routabel = 0;
					} else if (frontends.pollin(0))
					{
						msg = ZMsg.recvMsg(localfe);
						routabel = 1;
					} else break;

					if (routabel != 0 && args.length > 1 && rand.nextInt(5) == 0)
					{
						var random_peer = rand.nextInt(args.length) - 1;

						System.out.println("Random peer id `%s`".formatted(random_peer));


						msg.push(args[random_peer]);
						msg.send(cloudbe);
					} else
					{
						var frame = workers.remove(0);
						msg.wrap(frame);
						msg.send(localbe);
						capacity--;
					}
				}
			}
			while (workers.size() > 0)
			{
				var frame = workers.remove(0);
				frame.destroy();
			}

		}
	}


}
