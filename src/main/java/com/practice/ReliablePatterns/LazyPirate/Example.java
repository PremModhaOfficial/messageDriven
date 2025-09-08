package com.practice.ReliablePatterns.LazyPirate;


import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZMQ.Poller;

import lombok.AllArgsConstructor;
import zmq.ZMQ;

public class Example
{
    private final static String SERVER_ENDPOINT = "tcp://*:5557";
    private final static String CLIENT_ENDPOINT = "tcp://localhost:5557";

    private static class Client extends Thread
    {
        private final static int TOTOAL_RETIES   = 3;
        private final static int REQUEST_TIMEOUT = 2500;


        @Override
        public void run()
        {
            try (var ctx = new ZContext())
            {
                var req = ctx.createSocket(SocketType.REQ);
                req.setIdentity("client".getBytes(ZMQ.CHARSET));
                req.connect(CLIENT_ENDPOINT);

                var poller = ctx.createPoller(1);

                poller.register(req, Poller.POLLIN);

                var retries_left = TOTOAL_RETIES;
                var sequence     = 0;

                while (retries_left >= 0 && !currentThread().isInterrupted())
                {
                    var request = String.valueOf(++sequence);
                    req.send(request);

                    var expectReply = true;
                    while (expectReply)
                    {


                        if (poller.poll(REQUEST_TIMEOUT) == -1) break;

                        if (poller.pollin(0))
                        {
                            var reply = req.recvStr();
                            if (!reply.equals(String.valueOf(sequence)))
                            {
                                System.out.println("Mallformed Reply");
                            }

                            System.out.println("Connected to the server");

                            retries_left = TOTOAL_RETIES;
                            expectReply = false;

                        }
                        else if (--retries_left <= 0)
                        {
                            System.out.println("Server Unreachable");
                            break;
                        }
                        else
                        {
                            System.out.println("Retiring");

                        }
                    }
                }

            }
        }
    }

    @AllArgsConstructor
    private static class Server extends Thread
    {

        @AllArgsConstructor
        @lombok.Builder
        public static class Config
        {
            private int TIMES_NORMAL;
            private int TIMES_MAKE_WAIT;
        }

        private Config config = null;


        @Override
        public void run()
        {
            try (var ctx = new ZContext())
            {
                var listen = ctx.createSocket(SocketType.REP);
                listen.bind(SERVER_ENDPOINT);

                while (!isInterrupted())
                {
                    var msg = listen.recvStr();
                    if (config.TIMES_NORMAL > 0)
                    {
                        config.TIMES_NORMAL--;
                        listen.send(msg);
                    }
                    else if (config.TIMES_MAKE_WAIT > 0)
                    {
                        try
                        {
                            Thread.sleep(3000);
                        }
                        catch (InterruptedException interruptedException)
                        {
                        }
                        config.TIMES_MAKE_WAIT--;
                        listen.send(msg);
                    }
                    break;
                }

            }
        }
    }

    public static void main(String[] args)
    {


        new Thread(
                new Server(
                        Server.Config.builder()
                                     .TIMES_NORMAL(10)
                                     .TIMES_MAKE_WAIT(2)
                                     .build())
        ).start();
        new Thread(new Client()).start();
    }
}
