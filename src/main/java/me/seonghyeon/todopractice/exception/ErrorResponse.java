package me.seonghyeon.todopractice.exception;

public record ErrorResponse (

    String code,
    String message
) {}
