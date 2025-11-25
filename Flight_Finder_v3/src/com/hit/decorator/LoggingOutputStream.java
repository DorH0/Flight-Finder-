package com.hit.decorator;

import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public class LoggingOutputStream extends FilterOutputStream {
    public LoggingOutputStream(OutputStream out) {
        super(out);
    }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        System.out.println("Writing bytes: " + new String(b, off, len));
        super.write(b, off, len);
    }
}