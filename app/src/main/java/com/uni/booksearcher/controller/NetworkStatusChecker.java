package com.uni.booksearcher.controller;

/**
 * Simple abstraction for checking whether the device currently has network access.
 * Kept as a functional interface so tests can inject lambdas.
 */
@FunctionalInterface
public interface NetworkStatusChecker {
    boolean isNetworkAvailable();
}

