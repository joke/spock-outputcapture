package io.github.joke.test

import org.spockframework.runtime.InvalidSpecException
import spock.lang.Specification
import spock.util.EmbeddedSpecRunner

class InvalidFieldTypeTest extends Specification {

    def 'a String typed OutputCapture field fails the spec and names the field'() {
        when:
        def runner = new EmbeddedSpecRunner()
        runner.throwFailure = false
        def results = runner.run('''
            import io.github.joke.spockoutputcapture.OutputCapture
            import spock.lang.Specification

            class WrongTypeSpec extends Specification {

                @OutputCapture String logs

                def 'feature'() {
                    expect: true
                }
            }
        ''')
        def exception = results.failures[0].exception

        then:
        results.failures.size() == 1
        exception instanceof InvalidSpecException
        exception.message.startsWith('Wrong type for field logs.')
    }

    def 'the wrong type message lists both accepted declaration forms'() {
        when:
        def runner = new EmbeddedSpecRunner()
        runner.throwFailure = false
        def results = runner.run('''
            import io.github.joke.spockoutputcapture.OutputCapture
            import spock.lang.Specification

            class WrongTypeSpec extends Specification {

                @OutputCapture String logs

                def 'feature'() {
                    expect: true
                }
            }
        ''')
        def message = results.failures[0].exception.message

        then:
        message.contains('Choose either')
        message.contains('@io.github.joke.spockoutputcapture.OutputCapture logs')
        message.contains('@io.github.joke.spockoutputcapture.OutputCapture CapturedOutput logs')
    }
}
