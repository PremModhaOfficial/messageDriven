
package com.practice.AdvancedRequestReply.HighLevelApi;

import java.util.Arrays;
import java.util.LinkedList;

import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZFrame;
import org.zeromq.ZMQ.Poller;
import org.zeromq.ZMsg;
import org.zeromq.ZThread;
import org.zeromq.ZThread.IDetachedRunnable;

import com.practice.zeroUtil.ZHelper;


public class LoadBalancingBroker
{
    private static final byte[] WORKER_READY = {'\011'};
    private static final String FRONTEND     = "ipc://frontend.ipc";
    private static final String BACKEND      = "ipc://backend.ipc";
    private static final int    CLIENTS      = 10;
    private static final int    SERVERS      = 10;

    private static class ClentTask implements ZThread.IDetachedRunnable
    {

        @Override
        public void run(Object[] args)
        {
            try (var context = new ZContext())
            {
                var client = context.createSocket(SocketType.REQ);
                ZHelper.setId(client);
                client.connect(FRONTEND);

                client.send("HI");

                System.out.println("client got: %s".formatted(client.recvStr()));

            }
            catch (Exception exception)
            {
            }
        }
    }

    private static class Worker implements IDetachedRunnable
    {


        @Override
        public void run(Object[] args)
        {
            System.out.println(Thread.currentThread().threadId());
            try (var context = new ZContext())
            {
                var worker = context.createSocket(SocketType.REQ);
                ZHelper.setId(worker);
                worker.bind(BACKEND);

                var frame = new ZFrame(WORKER_READY);
                frame.send(worker, 0);

            }
            catch (Exception exception)
            {
            }
        }

    }

    public static void main(String[] args)
    {
        try (var context = new ZContext())
        {
            var frontend = context.createSocket(SocketType.ROUTER);
            var backend  = context.createSocket(SocketType.ROUTER);

            frontend.bind(FRONTEND);
            backend.bind(BACKEND);

            for (int i = 0; i < CLIENTS; i++)
                ZThread.start(new ClentTask());

            for (int i = 0; i < SERVERS; i++)
                ZThread.start(new Worker());


            var queue = new LinkedList<ZFrame>();

            while (!Thread.currentThread().isInterrupted())
            {
                var items = context.createPoller(2);

                items.register(backend, Poller.POLLIN);


                if (queue.size() > 0)
                    items.register(frontend, Poller.POLLIN);

                if (items.poll() < 0)
                    break;
                if (items.pollin(0))
                {
                    var message = ZMsg.recvMsg(backend);
                    if (message == null)
                        break;

                    var identity = message.unwrap();

                    queue.add(identity);

                    var frame = message.getFirst();

                    if (Arrays.equals(frame.getData(), WORKER_READY))
                    {
                        message.destroy();
                    }
                    else
                    {
                        message.send(frontend);
                    }
                }
                if (items.pollin(1))
                {

                    var message = ZMsg.recvMsg(frontend);

                    if (message != null)
                    {
                        message.wrap(queue.poll());
                        message.send(backend);
                    }
                }

            }

        }
        catch (Exception exception)
        {
        }
    }
}
