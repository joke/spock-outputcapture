package io.github.joke.test

import io.github.joke.spockoutputcapture.CapturedOutput
import io.github.joke.spockoutputcapture.OutputCapture
import org.spockframework.runtime.model.parallel.ExecutionMode
import spock.lang.Execution
import spock.lang.Specification

import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@Execution(ExecutionMode.CONCURRENT)
class ParallelRoutingTest extends Specification {

    static CountDownLatch bothStarted = new CountDownLatch(2)

    @OutputCapture CapturedOutput localLogs

    def 'feature A keeps its output apart from feature B'() {
        when:
        System.out.println('Hello A')
        bothStarted.countDown()
        def bothRan = bothStarted.await(5, TimeUnit.SECONDS)

        then:
        bothRan
        localLogs.toString().contains('Hello A')
        !localLogs.toString().contains('Hello B')
    }

    def 'feature B keeps its output apart from feature A'() {
        when:
        System.out.println('Hello B')
        bothStarted.countDown()
        def bothRan = bothStarted.await(5, TimeUnit.SECONDS)

        then:
        bothRan
        localLogs.toString().contains('Hello B')
        !localLogs.toString().contains('Hello A')
    }
}
