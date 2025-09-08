
package com.practice.AdvancedRequestReply;

import java.util.LinkedList;
import java.util.Queue;

import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZMQ.Poller;

import zmq.ZMQ;

public class LoadBalancingBroker
{

    private static final String CLIENT_CONNECTION_URL = "ipc://frontend.ipc";
    private static final String CLIENT_BIND_URL = CLIENT_CONNECTION_URL;

    private static final String SERVER_CONNECTION_URL = "ipc://backend.ipc";
    private static final String SERVER_BIND_URL = SERVER_CONNECTION_URL;

    private static class Client extends Thread
    {
        static int count = 0;
        private String id;

        public Client()
        {
            this.id = "Client " + count++;
        }

        @Override
        public void run()
        {
            try (var ctx = new ZContext())
            {
                var clent = ctx.createSocket(SocketType.REQ);
                clent.setIdentity(id.getBytes(ZMQ.CHARSET));
                clent.connect(CLIENT_CONNECTION_URL);

                clent.send("HELLo");
                System.out.println(clent.recvStr());

            } catch (Exception exception)
            {
            }
        }
    }

    private static class Worker extends Thread
    {
        static int count = 0;
        private String id;

        public Worker()
        {
            this.id = "Worker " + count++;
        }

        @Override
        public void run()
        {
            try (var ctx = new ZContext())
            {
                var worker = ctx.createSocket(SocketType.REQ);
                worker.setIdentity(id.getBytes(ZMQ.CHARSET));
                worker.connect(CLIENT_CONNECTION_URL);

                worker.send("HELLO i am worker");
                while (!Thread.currentThread().isInterrupted())
                {
                    var address = worker.recvStr();
                    var empty = worker.recvStr();

                    assert (empty.length() == 0);

                    var request = worker.recvStr();
                    System.out.println("Worker: " + request);

                    worker.sendMore(address);
                    worker.sendMore("");
                    worker.send("OK");
                }
            } catch (Exception exception)
            {
            }
        }
    }

    public static void main(String[] args)
    {
        try (var context = new ZContext())
        {

            var frontEnd = context.createSocket(SocketType.ROUTER);
            frontEnd.bind(CLIENT_BIND_URL);

            var backEnd = context.createSocket(SocketType.ROUTER);
            backEnd.bind(SERVER_BIND_URL);

            for (int i = 0; i < 10; i++) new Worker().start();
            for (int i = 0; i < 10; i++) new Client().start();


            Queue<String> workerQueue = new LinkedList<>();


            while (!Thread.currentThread().isInterrupted())
            {

                var items = context.createPoller(2);
                items.register(backEnd, Poller.POLLIN);

                if (workerQueue.size() > 0)
                    items.register(frontEnd, Poller.POLLIN);


                if (items.poll() < 0)
                    break;
                if (items.pollin(0))
                {
                    workerQueue.add(backEnd.recvStr());
                    var empty = backEnd.recvStr();

                    assert (empty.length() == 0);

                    var client_addr = backEnd.recvStr();

                    if (!client_addr.equals("ready"))
                    {
                        empty = backEnd.recvStr();
                        assert (empty.length() == 0);

                        var reply = backEnd.recvStr();
                        frontEnd.sendMore(client_addr);
                        frontEnd.sendMore("");
                        frontEnd.send(reply);

                    }

                }

                if (items.pollin(1))
                {

                }
            }

        } catch (Exception exception)
        {
        }
    }

    public static String getClientConnectionUrl()
    {
        return CLIENT_CONNECTION_URL;
    }

    public static String getClientBindUrl()
    {
        return CLIENT_BIND_URL;
    }

    public static String getServerConnectionUrl()
    {
        return SERVER_CONNECTION_URL;
    }

    public static String getServerBindUrl()
    {
        return SERVER_BIND_URL;
    }

}
