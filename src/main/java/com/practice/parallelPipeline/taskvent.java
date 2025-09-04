package com.practice.parallelPipeline;

import java.util.Random;
import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZMsg;

public class taskvent
{

    public static void main(String[] args)
    {
        try (var context = new ZContext())
        {
            var sender = context.createSocket(SocketType.PUSH);
            sender.bind("tcp://*:5555");
            var sink = context.createSocket(SocketType.PUSH);
            sink.connect("tcp://localhost:5556");

            System.out.println("Press Enter when the workers are ready: ");
            System.in.read();
            System.out.println("Sending tasks to workers\n");

            sink.send("0", 0);
            Random sRandom = new Random(System.currentTimeMillis());
            int task_nmbr;
            var total_millis = 0;
            for (task_nmbr = 0; task_nmbr < 100; task_nmbr++)
            {
                int workLoad;

                workLoad = sRandom.nextInt(100) + 1;
                total_millis += workLoad;
                System.out.println(workLoad + ".");
                var string = String.format("%d", workLoad);
                sender.send(string, 0);
            }
            System.out.println("Total cost: %d".formatted(total_millis));
            Thread.sleep(1000);
        } catch (Exception e)
        {
        }
    }
}
