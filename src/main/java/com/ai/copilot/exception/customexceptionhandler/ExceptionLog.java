package com.ai.copilot.exception.customexceptionhandler;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class ExceptionLog {
        private String exceptionType;
        private String message;
        private String request;
        private String requestURI;
        private LocalDateTime timeStamp;

        public ExceptionLog(String exceptionType, String message,String request,String requestURI) {
                this.exceptionType = exceptionType;
                this.message = message;
                this.timeStamp = LocalDateTime.now();
                this.request = request;
                this.requestURI = requestURI;
        }

}
