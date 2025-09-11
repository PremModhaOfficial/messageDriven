package com.practice.ReliablePatterns.ParanoidPirate;

import java.util.ArrayList;

import com.practice.ReliablePatterns.LazyPirate.Example.Client;

public class Orch
{

    public static void main(String[] args)
    {

        var threads = new ArrayList<Thread>(10);

        // Start the queue
        threads.add(new Thread(() -> {
            com.practice.ReliablePatterns.ParanoidPirate.ParanoidQueue.main(new String[0]);
        }, "ParanoidQueue"));

        // Start 4 workers
        for (int i = 0; i < 4; i++)
        {
            threads.add(new Thread(() -> {
                com.practice.ReliablePatterns.ParanoidPirate.ParanoidWorker.main(new String[0]);
            }, "ParanoidWorker-" + i));
        }

        // Start the client
        threads.add(new Client());

        // Start all threads
        threads.forEach(Thread::start);
        // Optionally, join all threads (if you want to wait for them to finish)
        // threads.forEach(t -> { try { t.join(); } catch (InterruptedException e) {} });
    }


}

