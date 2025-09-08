package com.practice.AdvancedPatterns.parallelPipelineKillSwich;

import org.zeromq.SocketType;
import org.zeromq.ZContext;

import zmq.ZMQ;

class sink
{

    public static void main(String[] args)
    {

        try (var context = new ZContext())
        {
            var pull = context.createSocket(SocketType.PULL);
            pull.bind("tcp://*:5556");

            var killSwich = context.createSocket(SocketType.PUB);
            killSwich.bind("tcp://*:5557");

            var receved = pull.recvStr();

            System.out.println("receved = " + receved);

            var t_start = System.currentTimeMillis();
            int taskNumber;
            for (taskNumber = 0; taskNumber < 100; taskNumber++)
            {
                receved = new String(pull.recv(0), ZMQ.CHARSET).trim();

                if ((taskNumber / 10) * 10 == taskNumber)
                {
                    System.out.print(":");

                }
                else
                {
                    System.out.print(".");
                }

            }
            var t_end = System.currentTimeMillis();

            System.out.println("total time = %d msecs".formatted(t_end - t_start));

            killSwich.send("SHUTDOWN ALL");

        }
        catch (Exception exception)
        {
            exception.printStackTrace();
        }
    }
}
