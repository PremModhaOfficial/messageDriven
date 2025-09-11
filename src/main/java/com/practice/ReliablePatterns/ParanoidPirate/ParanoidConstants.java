
package com.practice.ReliablePatterns.ParanoidPirate;

public class ParanoidConstants
{
    public static final int HEARTBEAT_LIVENESS = 3;
    public static final int HEARTBEAT_INTERVAL = 1000;

    public static final String PPP_READY     = "\001";
    public static final String PPP_HEARTBEAT = "\002";


    public static final String FRONTEND_PORT = "5557";
    public static final String BACKEND_PORT  = "5558";
    public static final String TCP_URL       = "tcp://%s:%s";


    static String getBind(String PORT)
    {
        return TCP_URL.formatted("*", PORT);
    }

    static String getConn(String PORT)
    {
        return TCP_URL.formatted("localhost", PORT);
    }


}
