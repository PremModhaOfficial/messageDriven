package com.practice.AdvancedPubSub.CloneServer;

import java.util.concurrent.atomic.AtomicLong;

public class CloneOne
{
    private static AtomicLong sequance = new AtomicLong();

    public static void main(String[] args)
    {
        new CloneOne().run();

    }

    private void run()
    {

    }

}
