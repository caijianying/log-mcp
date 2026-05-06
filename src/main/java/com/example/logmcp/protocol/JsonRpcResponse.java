
package com.example.logmcp.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.JsonNode;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class JsonRpcResponse {
    private String jsonrpc = "2.0";
    private JsonNode id;
    private Object result;
    private ErrorObject error;

    public static class ErrorObject {
        private int code;
        private String message;

        public ErrorObject(int code, String message) {
            this.code = code;
            this.message = message;
        }

        public int getCode() { return code; }
        public String getMessage() { return message; }
    }

    public String getJsonrpc() { return jsonrpc; }
    public JsonNode getId() { return id; }
    public void setId(JsonNode id) { this.id = id; }

    public Object getResult() { return result; }
    public void setResult(Object result) { this.result = result; }

    public ErrorObject getError() { return error; }
    public void setError(ErrorObject error) { this.error = error; }
}