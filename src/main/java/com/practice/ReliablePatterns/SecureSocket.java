package com.practice.ReliablePatterns;


import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZMsg;
import org.zeromq.ZMQ.Curve.KeyPair;

import com.practice.zeroUtil.ZHelper;

import lombok.AllArgsConstructor;
import lombok.NonNull;
import zmq.ZMQ;
import org.zeromq.ZMQ.Curve;


public class SecureSocket
{
    private final static String SERVER = "tcp://*:5558";
    private final static String CLIENT = "tcp://localhost:5558";


    public static void main(String[] args) throws InterruptedException
    {
        System.out.println(SERVER);
        Thread.sleep(2000);

        var serverKeyPair = Curve.generateKeyPair();

        new SecureServer(serverKeyPair).start();
        Thread.sleep(1000); // Give server time to bind
        new secureClient(serverKeyPair.publicKey.getBytes(ZMQ.CHARSET)).start();


    }

    @AllArgsConstructor
    private static class SecureServer extends Thread
    {
        private KeyPair keypair;

        @Override
        public void run()
        {
            try (var ctx = new ZContext())
            {
                assert (keypair != null);
                var server = ctx.createSocket(SocketType.REP);

                server.setCurvePublicKey(keypair.publicKey.getBytes(ZMQ.CHARSET));
                server.setCurveSecretKey(keypair.secretKey.getBytes(ZMQ.CHARSET));
                server.setCurveServer(true);

                server.bind(SERVER);

                while (!interrupted())
                {
                    var msg = ZMsg.recvMsg(server);
                    System.out.println("msg" + msg);
                    msg.getLast().reset("Server Received: %s".formatted(msg.getLast()));
                    msg.send(server);
                }

            }
        }
    }

    private static class secureClient extends Thread
    {
        @NonNull
        private byte[] serverPublicKey;


        public secureClient(byte[] serverPublicKey)
        {
            this.serverPublicKey = serverPublicKey;
        }

        @Override
        public void run()
        {
            try (var ctx = new ZContext())
            {
                var client = ctx.createSocket(SocketType.REQ);
                ZHelper.setId(client); // Set unique identity for Curve
                ZHelper.configureCurveSecurity(client, serverPublicKey);
                client.connect(CLIENT);

                try
                {
                    Thread.sleep(1000); // Allow time for connection
                }
                catch (InterruptedException e)
                {
                    Thread.currentThread().interrupt();
                    return;
                }

                var request_number = 0;

                while (!interrupted())
                {
                    var msg = new ZMsg();

                    msg.add("%s".formatted(++request_number));
                    msg.send(client);
                    msg.destroy();

                    var reply = ZMsg.recvMsg(client);

                    System.out.println(reply.toString());
                }

            }
        }
    }

}
