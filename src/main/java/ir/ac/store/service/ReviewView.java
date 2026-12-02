package ir.ac.store.service;

/** Public projection deliberately excludes contact data and customer identity. */
public record ReviewView(int id, String text, Integer rating) {}
