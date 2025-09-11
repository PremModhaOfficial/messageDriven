package com.practice.ReliablePatterns.SimplePirate;

import java.util.Random;

import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZFrame;
import org.zeromq.ZMsg;

import com.practice.zeroUtil.ZHelper;

import zmq.ZMQ;

public class PirateWorker
{
    private static final String WORKERS_READY = "\001";
    private static final Random rand          = new Random(System.nanoTime());

    public static void main(String[] args) throws InterruptedException
    {
        final String name = String.valueOf(System.nanoTime() % 10000 / 10);
        try (var ctx = new ZContext())
        {
            var req = ctx.createSocket(SocketType.REQ);
            ZHelper.setId(req);
            req.connect("tcp://localhost:5558");

            System.out.println("Woker: `%s` ready!! name(%s)".formatted(new String(req.getIdentity(), ZMQ.CHARSET), name));

            new ZFrame(WORKERS_READY).send(req, 0);

            var cycle = 0;
            while (true)
            {
                System.out.print(name);
                System.out.print(" ");
                System.out.println("works");
                var msg = ZMsg.recvMsg(req);
                if (msg == null) break;

                System.out.println(msg.toString());
                cycle++;

                if (cycle > 3 && rand.nextInt(5) == 0)
                {
                    System.out.println("fake cpu overload for \n::\n%s\n::\n".formatted(msg.toString()));
                    Thread.sleep(3000);
                }
                else if (cycle > 3 && rand.nextInt(5) == 0)
                {
                    System.out.println("Woker: `%s` is GONE!! name(%s)".formatted(new String(req.getIdentity(), ZMQ.CHARSET), name));
                    msg.destroy();
                    break;
                }
                msg.send(req);
            }
        }
    }

}
