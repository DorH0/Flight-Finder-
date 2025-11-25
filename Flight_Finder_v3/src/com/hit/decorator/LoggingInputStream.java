package com.hit.decorator;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;

public class LoggingInputStream extends FilterInputStream {
    public LoggingInputStream(InputStream in) {
        super(in);
    }

    @Override
    public int read() throws IOException {
        int data = super.read();
        System.out.println("Read byte: " + data);
        return data;
    }

    @Override
    public int read(byte[] b, int off, int len) throws IOException {
        int bytesRead = super.read(b, off, len);
        System.out.println("Read bytes: " + new String(b, off, bytesRead));
        return bytesRead;
    }
}