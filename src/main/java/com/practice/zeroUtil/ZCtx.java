
package com.practice.zeroUtil;

import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZMQ;

public final class ZCtx implements AutoCloseable
{
    public final ZContext context = new ZContext();

    public ZMQ.Socket sock(SocketType socketType)
    {
        return context.createSocket(socketType);
    }

    @Override
    public void close() throws Exception
    {
        context.close();
    }


}
