package io.github.joke.test

import spock.lang.Specification

class InterceptorThreadTest extends Specification {

    String initializerThread = Thread.currentThread().name
    String featureThread

    def 'initializer, feature and cleanup run on the same thread'() {
        when:
        featureThread = Thread.currentThread().name

        then:
        initializerThread == featureThread

        cleanup:
        assert Thread.currentThread().name == featureThread
    }

    def 'a second feature also runs initializer, feature and cleanup on one thread'() {
        when:
        featureThread = Thread.currentThread().name

        then:
        initializerThread == featureThread

        cleanup:
        assert Thread.currentThread().name == featureThread
    }
}
