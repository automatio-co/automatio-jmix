package ai.automatio.jmix;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * The settings of the add-on.
 *
 * @param apiKey the key of automatio.ai, {@code automatio.api-key} or the environment variable {@code AUTOMATIO_API_KEY}
 */
@ConfigurationProperties("automatio")
public record AutomatioProperties(String apiKey) {
}
