package com.practice.AdvancedPatterns.parallelPipelineKillSwich;

import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZMQ.Poller;

class worker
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

            var killSwich = context.createSocket(SocketType.SUB);
            killSwich.connect("tcp://localhost:5557");
            killSwich.subscribe("SHUTDOWN");
            var shuldKill = "";

            var items = context.createPoller(2);
            items.register(killSwich, Poller.POLLIN);
            items.register(pull, Poller.POLLIN);
            while (!Thread.currentThread().isInterrupted())
            {
                items.poll();
                if (items.pollin(1))
                {
                    var message = pull.recvStr(0);
                    var nsecs = Long.parseLong(message);

                    System.out.println(message + ".");
                    System.out.flush();

                    Thread.sleep(nsecs);
                    push.send("", 0);
                }
                if (items.pollin(0)) break;
            }

        } catch (Exception exception)
        {
            // TODO: handle exception
        }
    }

    @Override
    public String toString()
    {
        return "worker []";
    }
}
