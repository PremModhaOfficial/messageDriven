package com.practice.ActiveMQFun;

import javax.jms.DeliveryMode;
import javax.jms.JMSException;
import javax.jms.Session;

import org.apache.activemq.ActiveMQConnectionFactory;

public class Producer
{

    public static void main(String[] args) throws JMSException
    {
        // Connect to Docker broker
        var factory = new ActiveMQConnectionFactory("tcp://localhost:61616");
        var connection = factory.createConnection();
        connection.start();

        var session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
        var destination = session.createQueue("fun.start");
        var producer = session.createProducer(destination);
        producer.setDeliveryMode(DeliveryMode.NON_PERSISTENT);
        for (var i = 0; i < 100000; i++)
        {
            var text = "i is" + i;
            var message = session.createTextMessage(text);
            producer.send(message);
            System.out.println("Sent: " + message);
        }

        session.close();
        connection.close();
    }
}
