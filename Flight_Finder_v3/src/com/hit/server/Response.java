package com.hit.server;

public class Response {
    private Headers headers;
    private Body body;

    public Headers getHeaders() { return headers; }
    public Response setHeaders(Headers headers) {
        this.headers = headers;
        return this;
    }

    public Body getBody() { return body; }
    public Response setBody(Body body) {
        this.body = body;
        return this;
    }
}