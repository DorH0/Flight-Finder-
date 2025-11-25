package com.hit.server;

public class Request {
    private Headers headers;
    private Body body;

    public Headers getHeaders() {
        return headers;
    }

    public Request setHeaders(Headers headers) {
        this.headers = headers;
        return this;
    }

    public Body getBody() {
        return body;
    }

    public Request setBody(Body body) {
        this.body = body;
        return this;
    }
}