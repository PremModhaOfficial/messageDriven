

package com.practice.simple;

import java.util.concurrent.BlockingQueue;

public class MessageProducer implements Runnable
{
    private BlockingQueue<Message> queue;

    public MessageProducer(BlockingQueue<Message> queue)
    {
        this.queue = queue;
    }

    @Override
    public void run()
    {
        try
        {
            for (int i = 0; i < 50; i++)
            {
                var message = "Something need to happen [-" + Thread.currentThread().threadId() + "-" + i + "]";
                System.out.println("PROD :: %s :: ".formatted(Thread.currentThread().threadId()) + message);
                queue.put(new Message(message));
                Thread.sleep(1);
            }

            queue.put(new Message("END"));
            queue.put(new Message("END"));
        } catch (Exception exception)
        {
            exception.printStackTrace();
        }
    }


}
