package com.practice.ReliablePatterns.ParanoidPirate;

import static com.practice.ReliablePatterns.ParanoidPirate.ParanoidConstants.BACKEND_PORT;
import static com.practice.ReliablePatterns.ParanoidPirate.ParanoidConstants.FRONTEND_PORT;
import static com.practice.ReliablePatterns.ParanoidPirate.ParanoidConstants.HEARTBEAT_INTERVAL;
import static com.practice.ReliablePatterns.ParanoidPirate.ParanoidConstants.HEARTBEAT_LIVENESS;
import static com.practice.ReliablePatterns.ParanoidPirate.ParanoidConstants.PPP_HEARTBEAT;
import static com.practice.ReliablePatterns.ParanoidPirate.ParanoidConstants.PPP_READY;
import static com.practice.ReliablePatterns.ParanoidPirate.ParanoidConstants.getBind;

import java.util.Comparator;
import java.util.NavigableSet;
import java.util.TreeSet;

import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZFrame;
import org.zeromq.ZMQ.Poller;
import org.zeromq.ZMsg;

import lombok.EqualsAndHashCode;
import zmq.ZMQ;

public class ParanoidQueue
{
    public static final String FRONTEND_BIND = getBind(FRONTEND_PORT);
    public static final String BACKEND_BIND  = getBind(BACKEND_PORT);

    @EqualsAndHashCode(onlyExplicitlyIncluded = true)
    private static class Worker
    {
        @EqualsAndHashCode.Include
        String identity;

        ZFrame address;
        long   expiration;


        protected Worker(ZFrame address)
        {
            this.address = address;
            this.identity = new String(address.getData(), ZMQ.CHARSET);
            this.expiration = System.currentTimeMillis() + HEARTBEAT_INTERVAL * HEARTBEAT_LIVENESS;
        }

        protected void ready(NavigableSet<Worker> workers)
        {

            var it = workers.iterator();
            while (it.hasNext())
            {
                Worker worker = it.next();
                if (identity.equals(worker.identity))
                {
                    it.remove();
                    break;
                }
            }
            workers.add(this);
        }

        //  The next method returns the next available worker address:
        protected static ZFrame next(NavigableSet<Worker> workers)
        {
            Worker worker = workers.pollFirst();
            assert (worker != null);
            ZFrame frame = worker.address;
            return frame;
        }

        //  The purge method looks for and kills expired workers. We hold workers
        //  from oldest to most recent, so we stop at the first alive worker:
        protected static void purge(NavigableSet<Worker> workers)
        {
            var it = workers.iterator();
            while (it.hasNext())
            {
                Worker worker = it.next();
                if (System.currentTimeMillis() < worker.expiration)
                {
                    break;
                }
                it.remove();
            }
        }


    }


    public static void main(String[] args)
    {

        try (var ctx = new ZContext())
        {
            var frontEnd = ctx.createSocket(SocketType.ROUTER);
            var backEnd  = ctx.createSocket(SocketType.ROUTER);

            frontEnd.bind(FRONTEND_BIND);
            backEnd.bind(BACKEND_BIND);

            var workers = new TreeSet<Worker>(new Comparator<Worker>()
            {
                @Override
                public int compare(Worker a, Worker b)
                {
                    return Long.compare(a.expiration, b.expiration);
                }
            });

            var heartbeat_at = System.currentTimeMillis() + HEARTBEAT_INTERVAL;
            var poller       = ctx.createPoller(2);
            poller.register(backEnd, Poller.POLLIN);
            poller.register(frontEnd, Poller.POLLIN);

            while (true)
            {
                var workerAvailable = workers.size() > 0;
                if (poller.poll(HEARTBEAT_INTERVAL) == -1) break; // Interupted

                if (poller.pollin(0))
                {
                    var msg = ZMsg.recvMsg(backEnd);
                    assert (msg != null);

                    // add worker ref to the set of awailable workers
                    new Worker(msg.unwrap()).ready(workers);

                    if (msg.size() == 1)
                    {
                        var frame = msg.getFirst();
                        var data  = new String(frame.getData(), ZMQ.CHARSET);
                        if (!data.equals(PPP_READY) && !data.equals(PPP_HEARTBEAT))
                        {
                            System.out.println(
                                    "E: invalid message from worker"
                            );
                            msg.dump(System.out);
                        }
                        msg.destroy();
                    }
                    else msg.send(frontEnd);
                }
                if (workerAvailable && poller.pollin(1))
                {
                    var msg = ZMsg.recvMsg(frontEnd);
                    if (msg == null) break; // Interupted

                    msg.push(Worker.next(workers));
                    msg.send(backEnd);
                }
                if (System.currentTimeMillis() >= heartbeat_at)
                {
                    for (Worker worker : workers)
                    {

                        worker.address.send(
                                backEnd, ZFrame.REUSE + ZFrame.MORE
                        );
                        ZFrame frame = new ZFrame(PPP_HEARTBEAT);
                        frame.send(backEnd, 0);
                    }
                    long now = System.currentTimeMillis();
                    heartbeat_at = now + HEARTBEAT_INTERVAL;
                }
                Worker.purge(workers);
            }
            workers.clear();

        }
    }
}
