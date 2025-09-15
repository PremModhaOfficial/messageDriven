package com.practice.AdvancedPubSub;

import java.util.Random;

import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZMQ;

public class pathPub
{
    public static void main(String[] args) throws InterruptedException
    {
        try (var ctx = new ZContext())
        {
            var publisher = ctx.createSocket(SocketType.PUB);
            if (args.length > 0) publisher.connect(args[0]);
            else publisher.bind("tcp://*:5557");

            Thread.sleep(1000);

            //  Send out all 1,000 topic messages
            for (var topicNbr = 0; topicNbr < 1000; topicNbr++)
            {
                publisher.send(String.format("%03d", topicNbr), ZMQ.SNDMORE);
                publisher.send("Save Roger");

            }
            //  Send one random update per second
            var rand = new Random(System.currentTimeMillis());
            while (!Thread.currentThread().isInterrupted())
            {
                Thread.sleep(1000);
                publisher.send(
                        String.format("%03d", rand.nextInt(1000)), ZMQ.SNDMORE
                );
                publisher.send("Off with his head!");
            }
        }

    }
}
