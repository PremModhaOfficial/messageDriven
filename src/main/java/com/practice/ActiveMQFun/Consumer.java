package com.practice.ActiveMQFun;

import javax.jms.JMSException;
import javax.jms.Session;
import javax.jms.TextMessage;

import org.apache.activemq.ActiveMQConnectionFactory;

public class Consumer
{
    public static void main(String[] args) throws JMSException
    {
        var factory = new ActiveMQConnectionFactory("tcp://localhost:61616");
        var connection = factory.createConnection();
        connection.start();
        var session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
        var destination = session.createQueue("demo.queue");

        var consumer = session.createConsumer(destination);
        System.out.println("Getting Messages................");


        while (true)
        {
            var message = consumer.receive(1000);
            if (message instanceof TextMessage)
            {
                var textMessage = (TextMessage) message;
                System.out.println("Recieved: " + textMessage);
            } else if (message != null)
            {
                System.out.println("Recieved: " + message);
            }
        }

    }

}
