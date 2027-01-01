package ai.automatio.jmix;

import ai.automatio.Automatio;
import org.springframework.stereotype.Component;

/**
 * Gives the client for each question. An application that has more than one key, for example one for each tenant,
 * replaces this bean with a {@code @Primary} subclass.
 */
@Component("automatio_AutomatioClients")
public class AutomatioClients {
    private final AutomatioProperties properties;

    public AutomatioClients(AutomatioProperties properties) {
        this.properties = properties;
    }

    /** Is called on the server when somebody asks. */
    public Automatio client() {
        if (properties.apiKey() == null || properties.apiKey().isBlank()) {
            throw new IllegalStateException("Set automatio.api-key. A key is made at automatio.ai under Integrations, API keys.");
        }
        return new Automatio(properties.apiKey().strip());
    }
}
