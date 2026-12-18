package com.local.gittoolbox.core;

public record GitLastCommit(String shortHash, String author, long timeMillis, String summary) {
}
