
package com.practice.AdvancedPubSub;

import java.util.Random;

import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZMQ;

public class pathSub
{
    public static void main(String[] args)
    {
        try (var context = new ZContext())
        {
            var subscriber = context.createSocket(SocketType.SUB);
            if (args.length == 1)
                subscriber.connect(args[0]);
            else subscriber.connect("tcp://localhost:5556");

            var    rand         = new Random(System.currentTimeMillis());
            String subscription = String.format("%03d", rand.nextInt(1000));
            subscriber.subscribe(subscription.getBytes(ZMQ.CHARSET));

            while (true)
            {
                var topic = subscriber.recvStr();
                if (topic == null)
                    break;
                var data = subscriber.recvStr();
                assert (topic.equals(subscription));
                System.out.println(data);
            }
        }
    }
}
