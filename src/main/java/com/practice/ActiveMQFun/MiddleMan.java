package com.practice.ActiveMQFun;

import javax.jms.JMSException;
import javax.jms.Session;
import javax.jms.TextMessage;

import org.apache.activemq.ActiveMQConnectionFactory;

public class MiddleMan
{
    public static void main(String[] args) throws JMSException, InterruptedException
    {
        var factory = new ActiveMQConnectionFactory("tcp://localhost:61616");
        var connection = factory.createConnection();
        connection.start();
        var session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
        var toConsumer = session.createQueue("demo.queue");
        var fromProduser = session.createQueue("fun.start");

        var middleManConsumer = session.createConsumer(fromProduser);
        var middleManProducer = session.createProducer(toConsumer);


        System.out.println("READING Messages................");
        while (true)
        {
            var message = middleManConsumer.receive(1000);
            System.out.println("READING Messages................");
            System.out.println("READING Messages................");
            System.out.println(message);
            if (message instanceof TextMessage)
            {
                var textMessage = (TextMessage) message;
                System.out.println("Middle Recieved: " + textMessage);
            } else if (message != null)
            {
                System.out.println("Middle Recieved: " + message);
            }
            Thread.sleep(1000);
            middleManProducer.send(message);
        }

    }

}
