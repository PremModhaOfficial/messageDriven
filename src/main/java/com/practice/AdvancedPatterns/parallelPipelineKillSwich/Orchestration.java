package com.practice.AdvancedPatterns.parallelPipelineKillSwich;

public class Orchestration
{

    public static void main(String[] args)
    {

        new Thread(() -> sink.main(args)).start();

        new Thread(() -> worker.main(args)).start();
        new Thread(() -> worker.main(args)).start();
        new Thread(() -> worker.main(args)).start();

        new Thread(() -> taskvent.main(args)).start();

    }

}
