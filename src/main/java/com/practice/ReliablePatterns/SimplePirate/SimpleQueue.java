package com.practice.ReliablePatterns.SimplePirate;

import java.util.LinkedList;

import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZFrame;
import org.zeromq.ZMsg;
import org.zeromq.ZMQ.Poller;

import lombok.extern.slf4j.Slf4j;
import zmq.ZMQ;

@Slf4j
public class SimpleQueue
{
    private static final String WORKERS_READY = "\001";

    public static void main(String[] args)
    {
        try (var ctx = new ZContext())
        {

            var frontEnd = ctx.createSocket(SocketType.ROUTER);
            var backEnd  = ctx.createSocket(SocketType.ROUTER);

            frontEnd.bind("tcp://*:5557");
            backEnd.bind("tcp://*:5558");

            var poller = ctx.createPoller(2);

            poller.register(frontEnd, Poller.POLLIN);
            poller.register(backEnd, Poller.POLLIN);

            var workerQueue = new LinkedList<ZFrame>();

            while (true)
            {
                if (poller.poll(-1) == -1) break;

                if (poller.pollin(1))
                {
                    var workerRequest = ZMsg.recvMsg(backEnd);

                    if (workerRequest == null) break;

                    var workerName = workerRequest.unwrap();
                    workerQueue.offer(workerName);
                    log.info("workername :{}, queue: {}", workerName, workerQueue);


                    if (workerRequest.getFirst().getString(ZMQ.CHARSET).equals(WORKERS_READY))
                        workerRequest.destroy();
                    else
                        workerRequest.send(frontEnd);

                }

                if (!workerQueue.isEmpty() && poller.pollin(0))
                {
                    var clientRequest = ZMsg.recvMsg(frontEnd);
                    if (clientRequest == null) continue;
                    clientRequest.wrap(workerQueue.poll());
                    clientRequest.send(backEnd);
                }

            }
            while (0 < workerQueue.size()) workerQueue.removeFirst().destroy();
            workerQueue.clear();
        }
        // cleanup code
    }
}
