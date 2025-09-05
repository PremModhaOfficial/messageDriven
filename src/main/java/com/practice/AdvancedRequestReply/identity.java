package com.practice.AdvancedRequestReply;

import org.zeromq.SocketType;
import org.zeromq.ZMQ;
import org.zeromq.ZContext;

/**
 * Demonstrate identities as used by the request-reply pattern.
 */
public class identity
{
    public static void main(String[] args) throws InterruptedException
    {
        try (ZContext context = new ZContext())
        {
            var sink = context.createSocket(SocketType.ROUTER);
            sink.bind("inproc://example");

            Runnable server = () -> {
                while (!Thread.currentThread().isInterrupted())
                {
                    System.out.println("sink.recvStr() = " + sink.recvStr());
                }
            };

            var handle = new Thread(server);
            handle.start();

            //  First allow 0MQ to set the identity, [00] + random 4byte
            var anonymous = context.createSocket(SocketType.REQ);

            anonymous.connect("inproc://example");
            anonymous.send("ROUTER uses a generated UUID", 0);

            //  Then set the identity ourself
            var identified = context.createSocket(SocketType.REQ);
            identified.setIdentity("PEER2".getBytes(ZMQ.CHARSET));
            identified.connect("inproc://example");
            identified.send("ROUTER socket uses REQ's socket identity", 0);

            handle.join();

        }
    }
}
