package ai.automatio.jmix;

import io.jmix.core.annotation.JmixModule;
import io.jmix.core.impl.scanning.AnnotationScanMetadataReaderFactory;
import io.jmix.flowui.FlowuiConfiguration;
import io.jmix.flowui.sys.ActionsConfiguration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

/** The module of the add-on. The starter loads it. */
@Configuration
@ComponentScan
@ConfigurationPropertiesScan
@JmixModule(dependsOn = FlowuiConfiguration.class)
@PropertySource(name = "ai.automatio.jmix", value = "classpath:/ai/automatio/jmix/module.properties")
public class AutomatioConfiguration {

    @Bean("automatio_Actions")
    public ActionsConfiguration actions(ApplicationContext context, AnnotationScanMetadataReaderFactory readers) {
        ActionsConfiguration actions = new ActionsConfiguration(context, readers);
        actions.setBasePackages(List.of("ai.automatio.jmix"));
        return actions;
    }
}
