package com.practice;

import java.util.concurrent.LinkedBlockingQueue;

import com.practice.simple.Message;
import com.practice.simple.MessageConsumer;
import com.practice.simple.MessageProducer;

public class Main
{


    public static void main(String[] args)
    {
        var queue = new LinkedBlockingQueue<Message>();


        var producer  = new Thread(new MessageProducer(queue));
        var consumer1 = new Thread(new MessageConsumer(queue));

        var consumer2 = new Thread(new MessageConsumer(queue));


        producer.start();
        consumer1.start();
        consumer2.start();
    }
}
