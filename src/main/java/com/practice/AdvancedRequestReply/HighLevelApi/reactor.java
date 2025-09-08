
package com.practice.AdvancedRequestReply.HighLevelApi;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.Queue;

import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZFrame;
import org.zeromq.ZLoop;
import org.zeromq.ZLoop.IZLoopHandler;
import org.zeromq.ZMQ;
import org.zeromq.ZMQ.PollItem;
import org.zeromq.ZMQ.Poller;
import org.zeromq.ZMQ.Socket;
import org.zeromq.ZMsg;


public class reactor
{

    private static final byte[] WORKER_READY = {'\011'};
    private static final String FRONTEND = "ipc://frontend.ipc";
    private static final String BACKEND = "ipc://backend.ipc";
    private static final int CLIENTS = 10;
    private static final int SERVERS = 10;
    private static final IZLoopHandler backendHandler = new BackendHandler();
    private static final IZLoopHandler frontendHandler = new FrontendHandler();

    private static class FrontendHandler implements IZLoopHandler
    {

        @Override
        public int handle(ZLoop loop, PollItem item, Object arg)
        {
            var broker = (LBBroker) arg;

            var msg = ZMsg.recvMsg(broker.frontend);
            if (msg != null)
            {
                msg.wrap(broker.workers.poll());
                msg.send(broker.backend);


                if (broker.workers.size() == 0)
                {
                    loop.removePoller(new PollItem(broker.frontend, 0));
                }

            }

            return 0;
        }

    }

    private static class BackendHandler implements IZLoopHandler
    {

        @Override
        public int handle(ZLoop loop, PollItem item, Object arg)
        {
            var handlerContext = (LBBroker) arg;
            var msg = ZMsg.recvMsg(handlerContext.backend);
            if (msg != null)
            {
                var address = msg.unwrap();
                handlerContext.workers.add(address);

                // exactly one
                if (handlerContext.workers.size() == 1)
                {
                    loop.addPoller(new PollItem(handlerContext.frontend, Poller.POLLIN), frontendHandler, arg);
                }

                var frame = msg.getFirst();

                if (Arrays.equals(frame.getData(), WORKER_READY)) msg.destroy();
                else msg.send(handlerContext.frontend);
            }


            return 0;
        }
    }

    public static void main(String[] args)
    {
        try (var contetx = new ZContext())
        {
            var brok = new LBBroker();

            brok.backend = contetx.createSocket(SocketType.ROUTER);
            brok.frontend = contetx.createSocket(SocketType.ROUTER);

            brok.backend.bind(BACKEND);
            brok.frontend.bind(FRONTEND);

            brok.workers = new LinkedList<>();

            var loop = new ZLoop(contetx);
            var item = new PollItem(brok.backend, ZMQ.Poller.POLLIN);

            loop.addPoller(item, backendHandler, brok);


        } catch (Exception exception)
        {
        }
    }

    private static class LBBroker
    {
        Socket frontend; //  Listen to clients
        Socket backend;  //  Listen to workers
        Queue<ZFrame> workers;  //  List of ready workers
    };
}
