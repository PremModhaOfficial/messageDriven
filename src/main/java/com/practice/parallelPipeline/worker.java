package com.practice.parallelPipeline;

import org.zeromq.SocketType;
import org.zeromq.ZContext;

import zmq.ZMQ;

public class worker
{

    public static void main(String[] args)
    {

        try (var context = new ZContext())
        {
            var pull = context.createSocket(SocketType.PULL);
            pull.connect("tcp://localhost:5555");
            var push = context.createSocket(SocketType.PUSH);
            // push.bind("tcp://*:5556"); // NOTE: do not bind the first ones bind the worker will not be the first in all cases,
            push.connect("tcp://localhost:5556");


            while (!Thread.currentThread().isInterrupted())
            {

                var receved = pull.recvStr();

                var msec = Long.parseLong(receved);

                System.out.flush();
                System.out.println("receved = " + receved);

                Thread.sleep(msec);

                push.send(ZMQ.MESSAGE_SEPARATOR, 0);


            }

        } catch (Exception exception)
        {
            // TODO: handle exception
        }
    }
}
