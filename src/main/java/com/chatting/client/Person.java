package com.chatting.client;

import java.util.Scanner;

import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZMQ.Poller;

import org.zeromq.ZMsg;
import zmq.ZMQ;

import com.chatting.Const; // Importing constants

public class Person
{

    private final String  username;
    private final Scanner scanner;

    public Person(String username, Scanner scanner)
    {
        this.username = username;
        this.scanner = scanner;
    }

    public static void main(String[] args)
    {
        System.out.println("Welcome to Chatting App \n Enter your username: ");
        Scanner scanner  = new Scanner(System.in);
        var     username = scanner.nextLine();

        var person = new Person(username, scanner);

        person.start_chatting();

    }

    private void start_chatting()
    {
        try (var ctx = new ZContext())
        {
            var window = ctx.createSocket(SocketType.DEALER);
            window.setIdentity(username.getBytes(ZMQ.CHARSET));
            window.connect(Const.TCP_URL_CONN); // Using constant for connection URL

            var poller = ctx.createPoller(1);
            poller.register(window, Poller.POLLIN);

            while (true)
            {
                System.out.println("Enter receivers name");
                var recv = scanner.nextLine();
                System.out.print("you (" + username + "): ");
                var msg = scanner.nextLine();

                window.sendMore(recv);
                window.send(msg.getBytes(ZMQ.CHARSET));

                // Poll for incoming messages
                if (poller.poll(1000) > 0 && poller.pollin(0))
                {
                    var incoming = ZMsg.recvMsg(window);
                    if (incoming != null && incoming.size() >= 5)
                    {
                        incoming.pop(); // identity
                        incoming.pop(); // empty
                        var senderNameFrame = incoming.pop(); // sender name
                        incoming.pop(); // empty
                        var messageFrame = incoming.pop(); // message
                        var senderName   = new String(senderNameFrame.getData());
                        var message      = new String(messageFrame.getData());
                        System.out.printf("Message from %s: %s\n", senderName, message);
                        incoming.destroy();
                    }
                }
            }
        }
    }
}
