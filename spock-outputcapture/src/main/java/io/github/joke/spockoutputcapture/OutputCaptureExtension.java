package io.github.joke.spockoutputcapture;

import groovy.lang.GroovyObject;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.VisibleForTesting;
import org.spockframework.runtime.IStandardStreamsListener;
import org.spockframework.runtime.InvalidSpecException;
import org.spockframework.runtime.StandardStreamsCapturer;
import org.spockframework.runtime.extension.IAnnotationDrivenExtension;
import org.spockframework.runtime.extension.IMethodInvocation;
import org.spockframework.runtime.model.FieldInfo;
import org.spockframework.runtime.model.SpecInfo;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static java.util.stream.Collectors.toList;

public class OutputCaptureExtension implements IAnnotationDrivenExtension<OutputCapture> {

    private final Map<FieldInfo, CapturedOutputImpl> fieldBuffers = new ConcurrentHashMap<>();

    private final ThreadLocal<List<CapturedOutputImpl>> featureBuffers = new ThreadLocal<>();

    @Override
    public void visitFieldAnnotation(final OutputCapture annotation, final FieldInfo field) {
        if (!field.getReflection().getType().isAssignableFrom(CapturedOutput.class)) {
            throw new InvalidSpecException(
                    "Wrong type for field " + field.getName() + ".\n" +
                            "@io.github.joke.spockoutputcapture.OutputCapture can only be placed on fields whose type CapturedOutput can be assigned to.\n" +
                            "Choose either\n" +
                            "@io.github.joke.spockoutputcapture.OutputCapture logs\n" +
                            "or\n" +
                            "@io.github.joke.spockoutputcapture.OutputCapture CapturedOutput logs");
        }
        fieldBuffers.put(field, new CapturedOutputImpl());
    }

    @Override
    public void visitSpec(final SpecInfo spec) {
        final StandardStreamsCapturer capturer = new StandardStreamsCapturer();
        capturer.addStandardStreamsListener(new Listener(fieldBuffers, featureBuffers));
        spec.addInitializerInterceptor(this::interceptInitializer);
        spec.addSharedInitializerInterceptor(invocation -> interceptSharedInitializer(invocation, capturer));
        spec.addCleanupInterceptor(this::interceptCleanup);
        spec.addCleanupSpecInterceptor(invocation -> interceptCleanupSpec(invocation, capturer));
    }

    @VisibleForTesting
    protected void interceptInitializer(final IMethodInvocation invocation) throws Throwable {
        final List<CapturedOutputImpl> buffers = fieldBuffers.keySet().stream()
                .filter(fieldInfo -> !fieldInfo.isShared())
                .map(fieldInfo -> createBufferFor(fieldInfo, (GroovyObject) invocation.getInstance()))
                .collect(toList());
        featureBuffers.set(buffers);
        invocation.proceed();
    }

    @VisibleForTesting
    protected void interceptSharedInitializer(final IMethodInvocation invocation, final StandardStreamsCapturer capturer) throws Throwable {
        capturer.start();
        fieldBuffers.keySet().stream()
                .filter(FieldInfo::isShared)
                .forEach(fieldInfo -> createBufferFor(fieldInfo, (GroovyObject) invocation.getInstance())
        );
        invocation.proceed();
    }

    @VisibleForTesting
    protected void interceptCleanup(final IMethodInvocation invocation) throws Throwable {
        try {
            invocation.proceed();
        } finally {
            featureBuffers.remove();
        }
    }

    @VisibleForTesting
    protected void interceptCleanupSpec(final IMethodInvocation invocation, final StandardStreamsCapturer capturer) throws Throwable {
        capturer.stop();
        invocation.proceed();
    }

    @VisibleForTesting
    CapturedOutputImpl createBufferFor(final FieldInfo fieldInfo, final GroovyObject instance) {
        final CapturedOutputImpl buffer = new CapturedOutputImpl();
        fieldBuffers.put(fieldInfo, buffer);
        final String fieldName = fieldInfo.getReflection().getName();
        instance.getMetaClass().setProperty(instance, fieldName, buffer);
        return buffer;
    }

    @RequiredArgsConstructor
    private static class Listener implements IStandardStreamsListener {

        private final Map<FieldInfo, CapturedOutputImpl> fieldBuffers;

        private final ThreadLocal<List<CapturedOutputImpl>> featureBuffers;

        @Override
        public void standardOut(final String message) {
            append(message);
        }

        @Override
        public void standardErr(final String message) {
            append(message);
        }

        @VisibleForTesting
        void append(final String message) {
            fieldBuffers.entrySet().stream()
                    .filter(entry -> entry.getKey().isShared())
                    .forEach(entry -> entry.getValue().append(message));
            final List<CapturedOutputImpl> buffers = featureBuffers.get();
            if (buffers != null) {
                buffers.forEach(capturedOutput -> capturedOutput.append(message));
            }
        }
    }
}
