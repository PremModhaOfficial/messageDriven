package com.practice.AdvancedRequestReply;

import java.util.Random;

import org.zeromq.SocketType;
import org.zeromq.ZContext;

import zmq.ZMQ;

public class routerTodealer
{
    private static final Random RANDOM = new Random(System.currentTimeMillis());
    private static final int NBR_WORKERS = 10;


    public static class Worker extends Thread
    {
        @Override
        public void run()
        {
            try (var context = new ZContext())
            {

                var worker = context.createSocket(SocketType.DEALER);
                String name = "worker-" + Thread.currentThread().threadId();
                worker.setIdentity(name.getBytes(ZMQ.CHARSET));
                worker.connect("tcp://localhost:5555");

                var total = 0;

                while (true)
                {

                    worker.sendMore("");
                    worker.send("READY");

                    worker.recv();
                    var workLoad = worker.recvStr();

                    if (workLoad.equals("DONE"))
                    {
                        System.out.println("[%s] Finished work: %s".formatted(name, total));
                        break;
                    }

                    total++;

                    try
                    {
                        Thread.sleep(RANDOM.nextInt(500) + 1);
                    } catch (Exception exception)
                    {
                    }
                }
            } catch (Exception exception)
            {
            }
        }

    }

    public static void main(String[] args) throws Exception
    {
        try (var context = new ZContext())
        {
            var broker = context.createSocket(SocketType.ROUTER);

            broker.bind("tcp://*:5555");

            for (var i = 0; i < NBR_WORKERS; i++)
            {
                var worker = new Worker();
                worker.start();
            }

            var endTime = System.currentTimeMillis() + 50;
            var total_fiered = 0;

            while (true)
            {
                var identity = broker.recvStr();
                broker.sendMore(identity);
                broker.recv(); // delem
                broker.recv(); // reply 
                // send work
                broker.sendMore("");

                if (System.currentTimeMillis() < endTime)
                {
                    broker.send("WORK HARDER");
                } else
                {
                    broker.send("DONE");
                    if (++total_fiered == NBR_WORKERS)
                        break;
                }

            }


        } catch (Exception exception)
        {
        }

    }

}
