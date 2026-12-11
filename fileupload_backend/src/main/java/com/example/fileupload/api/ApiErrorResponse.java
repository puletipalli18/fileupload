package com.example.fileupload.api;

public record ApiErrorResponse(int status, String error, String message) {
}
