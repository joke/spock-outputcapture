package io.github.joke.spockoutputcapture;

import org.jetbrains.annotations.VisibleForTesting;

import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import java.util.regex.Pattern;

import static java.util.Collections.emptyList;
import static java.util.regex.Pattern.compile;
import static java.util.stream.Collectors.toList;

public class CapturedOutputImpl implements CapturedOutput {

    private static final Pattern NEWLINES = compile("(\\r\\n|\\n|\\r)");

    private final ReentrantLock lock = new ReentrantLock();

    // The buffer belongs to one capture scope: the feature or spec whose @OutputCapture field holds it. It is emptied
    // by clear(), so it does not outlive the scope that filled it.
    @SuppressWarnings("PMD.AvoidStringBufferField")
    private final StringBuilder buffer = new StringBuilder();

    @Override
    public String toString() {
        lock.lock();
        try {
            return buffer.toString();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<String> getLines() {
        lock.lock();
        try {
            if (buffer.length() == 0) {
                return emptyList();
            }
            return NEWLINES.splitAsStream(buffer.toString())
                    .collect(toList());
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void clear() {
        lock.lock();
        try {
            buffer.setLength(0);
        } finally {
            lock.unlock();
        }
    }

    @VisibleForTesting
    StringBuilder append(final String str) {
        lock.lock();
        try {
            return buffer.append(str);
        } finally {
            lock.unlock();
        }
    }

}
