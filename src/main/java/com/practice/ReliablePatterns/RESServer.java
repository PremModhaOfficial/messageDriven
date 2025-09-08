package com.practice.ReliablePatterns;

import java.util.Random;

import org.zeromq.SocketType;
import org.zeromq.ZContext;

public class RESServer
{
    private static final String SERVER_ENDPOINT = "tcp://*:5557";

    public static void main(String[] args) throws InterruptedException
    {

        var rand = new Random(System.nanoTime());
        try (var context = new ZContext())
        {
            var server = context.createSocket(SocketType.REP);
            // server.setCurveServer(true)
            server.bind(SERVER_ENDPOINT);

            var cycles = 0;
            while (true)
            {
                var request = server.recvStr();
                cycles++;

                //  Simulate various problems, after a few cycles
                if (cycles > 3 && rand.nextInt(3) == 0)

                {
                    System.out.println("I: simulating a crash");
                    break;
                }
                else if (cycles > 3 && rand.nextInt(3) == 0)
                {
                    System.out.println("I: simulating CPU overload");
                    Thread.sleep(2000);
                }
                System.out.printf("I: normal request (%s)\n", request);
                Thread.sleep(1000); //  Do some heavy work
                server.send(request);
            }
        }

    }
}
