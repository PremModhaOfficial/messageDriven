
package com.practice.ReliablePatterns.SecureSock;

import org.zeromq.SocketType;
import org.zeromq.ZContext;

import com.practice.zeroUtil.ZHelper;

import lombok.AllArgsConstructor;
import lombok.NonNull;


public class Example2
{
    private final static String SERVER = "tcp://*:5557";
    private final static String CLIENT = "tcp://localhost:5557";

    public static void main(String[] args)
    {
        System.out.println(SERVER);
        Thread.sleep(2000);
        new secureClient("prem".getBytes()).start();
    }

    @AllArgsConstructor
    private static class secureClient extends Thread
    {

        @NonNull
        private byte[] serverPublicKey;


        @Override
        public void run()
        {


            try (var ctx = new ZContext())
            {
                var client = ctx.createSocket(SocketType.REQ);
                ZHelper.configureCurveSecurity(client, serverPublicKey);
                client.connect(CLIENT);


            }
        }
    }

}
