package com.sp.springaievaluator.exception;

public class InvalidAnswerException extends RuntimeException {

    public InvalidAnswerException(String question, String answer) {
        super("Invalid answer for " + question + ": " + answer);
    }
}
