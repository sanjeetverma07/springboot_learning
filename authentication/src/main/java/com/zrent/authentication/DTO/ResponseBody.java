package com.zrent.authentication.DTO;

import org.springframework.stereotype.Controller;

@Controller
public class ResponseBody {
    private String status;
    private String body;

    public ResponseBody() {
    }
    public ResponseBody(String status, String body) {
        this.status = status;
        this.body = body;
    }

    public String getStatus() {
        return status;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
