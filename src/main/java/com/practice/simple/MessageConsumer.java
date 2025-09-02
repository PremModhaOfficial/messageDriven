
package com.practice.simple;

import java.util.concurrent.BlockingQueue;

public class MessageConsumer implements Runnable
{


    private BlockingQueue<Message> queue;

    public MessageConsumer(BlockingQueue<Message> queue)
    {
        this.queue = queue;
    }

    @Override
    public void run()
    {
        try
        {
            while (true)
            {
                var message = queue.take();
                System.out.println("CONS :: %s :: ".formatted(Thread.currentThread().threadId()) + message);
                if (message.getMessage().equals("END"))
                {
                    return;

                }
            }

        } catch (Exception exception)
        {
            exception.printStackTrace();
        }
    }


}
