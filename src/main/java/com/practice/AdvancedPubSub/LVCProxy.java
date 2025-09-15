package com.practice.AdvancedPubSub;

import java.util.HashMap;
import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZFrame;
import org.zeromq.ZMQ.Poller;

import zmq.ZMQ;

public class LVCProxy
{
    /**
     * @param args
     */
    public static void main(String[] args)
    {

        try (var ctx = new ZContext())
        {
            var frontEnd = ctx.createSocket(SocketType.SUB);
            frontEnd.subscribe(ZMQ.SUBSCRIPTION_ALL);
            frontEnd.bind("tcp://*:5557");

            var backEnd = ctx.createSocket(SocketType.XPUB);
            backEnd.bind("tcp://*:5556");

            var cache = new HashMap<String, String>();

            var poller = ctx.createPoller(2);
            poller.register(frontEnd, Poller.POLLIN);
            poller.register(backEnd, Poller.POLLIN);

            while (true)
            {
                if (poller.poll() == -1) break;// interrupt
                if (poller.pollin(0))
                {
                    var topic    = frontEnd.recvStr();
                    var contents = frontEnd.recvStr();

                    if (topic == null) break; // interrupt
                    cache.put(topic, contents);

                    backEnd.sendMore(topic);
                    backEnd.send(contents);
                }
                if (poller.pollin(1))
                {
                    var frame = ZFrame.recvFrame(backEnd);
                    if (frame == null) break; // interrupt

                    var event = frame.getData();

                    if (event[0] == 1)
                    {
                        var requested_topic = new String(event, 1, event.length - 1, ZMQ.CHARSET);
                        var lv_cache        = cache.get(requested_topic);

                        if (lv_cache == null) continue;
                        System.out.println("Cache HIT::::::::");
                        System.out.println("::%s::&s::".formatted(requested_topic, lv_cache));
                        System.out.println();

                        backEnd.sendMore(requested_topic);
                        backEnd.send(lv_cache);
                    }
                    frame.destroy();
                }
            }


        }
    }
}
