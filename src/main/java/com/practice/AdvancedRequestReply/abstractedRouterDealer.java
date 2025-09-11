package com.practice.AdvancedRequestReply;

import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZMQ.Socket;

import com.practice.parallelPipeline.worker;

import zmq.ZMQ;

public class abstractedRouterDealer
{

    private static class Worker extends Thread
    {


        @Override
        public void run()
        {
            System.out.println(threadId() + " Started the work");

            try (var context = new ZContext())
            {
                var dealer = context.createSocket(SocketType.DEALER);
                dealer.setIdentity("worker-%s".formatted(threadId()).getBytes(ZMQ.CHARSET));
                dealer.connect("tcp:localhost:5555");

                var total_work = 0;

                while (true)
                {
                    sendWithDelem(dealer, "Ready");
                }

            }
            catch (Exception exception)
            {
            }
        }

        private void sendWithDelem(Socket dealer, String message)
        {
            dealer.send("");
            dealer.send(message);
        }
    }


}
