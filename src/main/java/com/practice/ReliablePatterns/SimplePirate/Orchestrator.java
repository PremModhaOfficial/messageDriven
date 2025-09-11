
package com.practice.ReliablePatterns.SimplePirate;

import java.util.concurrent.Executors;
import com.practice.ReliablePatterns.LazyPirate.Example;

public class Orchestrator
{


    public static void main(String[] args)
    {
        var execs = Executors.newFixedThreadPool(10);
        execs.submit(new runServer());
        execs.submit(new runServer());
        execs.submit(new runServer());
        execs.submit(new runServer());


        execs.submit(new runProxy());

        execs.submit(new runCLient());
        execs.submit(new runCLient());
        execs.submit(new runCLient());
        execs.submit(new runCLient());


    }

    static private class runServer implements Runnable
    {
        @Override
        public void run()
        {
            try
            {
                PirateWorker.main(null);
            }
            catch (InterruptedException interruptedException)
            {
                interruptedException.printStackTrace();
            }
        };
    }

    static private class runCLient implements Runnable
    {
        @Override
        public void run()
        {
            var client = new Example.Client();
            client.run();
        };
    }

    static private class runProxy implements Runnable
    {

        @Override
        public void run()
        {
            SimpleQueue.main(null);
        }

    }


}
