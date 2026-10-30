package io.github.joke.test

import io.github.joke.spockoutputcapture.CapturedOutput
import io.github.joke.spockoutputcapture.OutputCapture
import spock.lang.Shared
import spock.lang.Specification
import spock.lang.Stepwise

@Stepwise
class ThreadRoutingTest extends Specification {

    @Shared @OutputCapture CapturedOutput globalLogs
    @OutputCapture CapturedOutput localLogs

    def 'output written by the feature thread reaches the local field'() {
        when:
        System.out.println('Hello Feature')

        then:
        localLogs.toString().contains('Hello Feature')
    }

    def 'output from a worker thread stays out of the local field and reaches the shared field'() {
        when:
        def worker = Thread.start { System.out.println('Hello Worker') }
        worker.join()

        then:
        !localLogs.toString().contains('Hello Worker')
        globalLogs.toString().contains('Hello Worker')
    }
}
