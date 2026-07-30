package com.example.hw2.model;

/** Worker of a given level whose salary is at least the requested minimum. */
public record WorkerByLevel(String name, String level, int salary) {
}
