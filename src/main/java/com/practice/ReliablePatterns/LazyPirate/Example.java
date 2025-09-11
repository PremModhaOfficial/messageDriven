package com.practice.ReliablePatterns.LazyPirate;


import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZMQ;
import org.zeromq.ZMQ.Poller;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Example
{
    private final static String SERVER_ENDPOINT = "tcp://*:5557";
    private final static String CLIENT_ENDPOINT = "tcp://localhost:5557";

    @Slf4j
    public static class Client extends Thread
    {
        private final static int TOTAL_RETRIES   = 3;
        private final static int REQUEST_TIMEOUT = 2500;


        @Override
        public void run()
        {
            final String name = String.valueOf(System.nanoTime() % 10000 / 10);
            try (var ctx = new ZContext())
            {
                var req = ctx.createSocket(SocketType.REQ);
                req.setIdentity("client".getBytes(ZMQ.CHARSET));
                req.connect(CLIENT_ENDPOINT);

                var poller = ctx.createPoller(1);

                poller.register(req, Poller.POLLIN);

                var retriesLeft = TOTAL_RETRIES;
                var sequence    = 0;

                while (retriesLeft >= 0 && !currentThread().isInterrupted())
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
                                System.out.println("Malformed Reply");
                            }

                            System.out.println("Received reply from server");

                            retriesLeft = TOTAL_RETRIES;
                            expectReply = false;

                        }
                        else if (--retriesLeft <= 0)
                        {
                            // System.out.println("Server Unreachable from client `%s`".formatted(name));
                            log.error("Unreachable name: {} client shutting down", name);
                            break;
                        }
                        else
                        {
                            System.out.println("Retrying...");
                            try
                            {
                                Thread.sleep(1000); // Add a delay between retris
                            }
                            catch (InterruptedException e)
                            {
                                currentThread().interrupt(); // Restore interrupted state
                                break; // Exit retry loop if interrupted
                            }
                        }
                    }
                }

            }
        }
    }

    @AllArgsConstructor
    private static class Server extends Thread
    {

        public static class retriesLeft
        {
            private int TIMES_NORMAL;
            private int TIMES_MAKE_WAIT;

            public retriesLeft(int TIMES_NORMAL, int TIMES_MAKE_WAIT)
            {
                if (TIMES_NORMAL < 0 || TIMES_MAKE_WAIT < 0)
                {
                    throw new IllegalArgumentException("TIMES_NORMAL and TIMES_MAKE_WAIT must be non-negative");
                }
                this.TIMES_NORMAL = TIMES_NORMAL;
                this.TIMES_MAKE_WAIT = TIMES_MAKE_WAIT;
            }
        }

        private final retriesLeft config;


        @Override
        public void run()
        {
            try (var ctx = new ZContext())
            {
                var listen = ctx.createSocket(SocketType.REP);
                listen.bind(SERVER_ENDPOINT);

                System.out.println("Server started");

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
                            System.err.println("Interrupted during sleep: " + interruptedException.getMessage());
                            currentThread().interrupt(); // Restore interrupted state
                            break;
                        }
                        config.TIMES_MAKE_WAIT--;
                        listen.send(msg);
                    }
                }
                System.out.println("Server stopped");

            }
        }
    }

    public static void main(String[] args)
    {


        new Thread(
                new Server(
                        new Server.retriesLeft(10, 2)
                )
        ).start();
        new Thread(new Client()).start();
    }
}
