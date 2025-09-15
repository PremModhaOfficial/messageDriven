package com.practice.AdvancedPubSub.CloneServer;

import java.nio.ByteBuffer;

import org.zeromq.ZMQ.Socket;

import lombok.AllArgsConstructor;
import lombok.Data;
import zmq.ZMQ;

@Data
@AllArgsConstructor
public class kvsimple
{
    private final String key;
    private long         sequence;
    private final byte[] body;

    public void send(Socket publisher)
    {

        publisher.send(key.getBytes(ZMQ.CHARSET), ZMQ.ZMQ_SNDMORE);

        ByteBuffer bb = ByteBuffer.allocate(8);
        bb.asLongBuffer().put(sequence);
        publisher.send(bb.array(), ZMQ.ZMQ_SNDMORE);

        publisher.send(body, 0);
    }

    public static kvsimple recv(Socket updates)
    {
        byte[] data = updates.recv(0);
        if (data == null || !updates.hasReceiveMore())
            return null;
        String key = new String(data, ZMQ.CHARSET);
        data = updates.recv(0);
        if (data == null || !updates.hasReceiveMore())
            return null;
        Long   sequence = ByteBuffer.wrap(data).getLong();
        byte[] body     = updates.recv(0);
        if (body == null || updates.hasReceiveMore())
            return null;

        return new kvsimple(key, sequence, body);
    }
}
