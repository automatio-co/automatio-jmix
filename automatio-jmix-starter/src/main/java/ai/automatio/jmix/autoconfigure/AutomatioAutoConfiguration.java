package ai.automatio.jmix.autoconfigure;

import ai.automatio.jmix.AutomatioConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Import;

@AutoConfiguration
@Import(AutomatioConfiguration.class)
public class AutomatioAutoConfiguration {
}
