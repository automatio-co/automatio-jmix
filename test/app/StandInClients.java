package io.jmix.petclinic;

import ai.automatio.Automatio;
import ai.automatio.StandIn;
import ai.automatio.jmix.AutomatioClients;
import ai.automatio.jmix.AutomatioProperties;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/** Sends the calls to test/stand-in.mjs, with the key from the settings. */
@Primary
@Component
public class StandInClients extends AutomatioClients {
    private final AutomatioProperties properties;

    public StandInClients(AutomatioProperties properties) {
        super(properties);
        this.properties = properties;
    }

    @Override
    public Automatio client() {
        return StandIn.client(properties.apiKey());
    }
}
