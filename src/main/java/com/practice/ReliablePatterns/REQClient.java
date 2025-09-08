package com.practice.ReliablePatterns;

import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZMQ.Poller;

public class REQClient
{
    private static final int    TOTAL_RETIRES   = 3;
    private static final int    REQUEST_TIMEOUT = 2500;
    private static final String SERVER_ENDPOINT = "tcp://localhost:5557";

    public static void main(String[] args)
    {

        try (var ctx = new ZContext())
        {
            var client = ctx.createSocket(SocketType.REQ);
            assert (client != null);
            client.connect(SERVER_ENDPOINT);

            var poller = ctx.createPoller(1);
            poller.register(client, Poller.POLLIN);

            var sequace     = 0;
            var retriesLeft = TOTAL_RETIRES;
            while (retriesLeft > 0 && !Thread.currentThread().isInterrupted())
            {
                var request = String.format("%s", sequace);
                client.send(request);

                var expected_reply = 1;
                while (expected_reply > 0)
                {
                    if (poller.poll(REQUEST_TIMEOUT) == -1) break; // interrupted

                    if (poller.pollin(0))
                    {
                        var reply = client.recvStr();
                        if (reply == null) break; // inturrupted

                        if (Integer.parseInt(reply) == expected_reply)
                        {
                            System.out.println("Server replied OK: (%s)".formatted(reply));
                            retriesLeft = TOTAL_RETIRES;
                            expected_reply = 0;
                        }
                        else System.out.println("Malforemd reply %s".formatted(reply));
                    }
                    else if (--retriesLeft == 0)
                    {
                        System.out.println("E: server seems to be offline");
                        break;
                    }
                    else
                    {
                        System.out.println("W: no respoce form the server retring...");
                    }
                    poller.unregister(client);
                    client.close();

                    client = ctx.createSocket(SocketType.REQ);
                    client.connect(SERVER_ENDPOINT);
                    poller.register(client, Poller.POLLIN);

                    client.send(request);
                }
            }


        }


    }
}
