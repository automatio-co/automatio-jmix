package ai.automatio.jmix;

import io.jmix.core.AccessManager;
import io.jmix.core.EntityStates;
import io.jmix.core.FileRef;
import io.jmix.core.MessageTools;
import io.jmix.core.Metadata;
import io.jmix.core.MetadataTools;
import io.jmix.core.entity.EntityValues;
import io.jmix.core.metamodel.model.MetaClass;
import io.jmix.core.metamodel.model.MetaProperty;
import io.jmix.flowui.accesscontext.UiEntityAttributeContext;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/** Writes a record as text: one line for each attribute, with the names and formats the person sees on the screen. */
@Component("automatio_RecordText")
public class RecordText {
    private final Metadata metadata;
    private final MetadataTools metadataTools;
    private final MessageTools messageTools;
    private final EntityStates entityStates;
    private final AccessManager accessManager;

    public RecordText(Metadata metadata, MetadataTools metadataTools, MessageTools messageTools,
                      EntityStates entityStates, AccessManager accessManager) {
        this.metadata = metadata;
        this.metadataTools = metadataTools;
        this.messageTools = messageTools;
        this.entityStates = entityStates;
        this.accessManager = accessManager;
    }

    /**
     * Only what is loaded and what the current user may see. Ids, system and secret attributes, lists and files are left out.
     */
    public String of(Object entity) {
        MetaClass metaClass = metadata.getClass(entity);
        List<String> lines = new ArrayList<>();
        lines.add(messageTools.getEntityCaption(metaClass));
        metaClass.getProperties().stream()
                .filter(property -> isShown(metaClass, property) && entityStates.isLoaded(entity, property.getName()))
                .forEach(property -> {
                    Object value = EntityValues.getValue(entity, property.getName());
                    if (value != null && !(value instanceof String text && text.isBlank())) {
                        lines.add(messageTools.getPropertyCaption(metaClass, property.getName()) + ": "
                                + metadataTools.format(value, property));
                    }
                });
        return String.join("\n", lines);
    }

    private boolean isShown(MetaClass metaClass, MetaProperty property) {
        if (metadataTools.isSystem(property) || metadataTools.isSystemLevel(property) || metadataTools.isSecret(property)
                || property.getRange().getCardinality().isMany()
                || property.getJavaType() == byte[].class || property.getJavaType() == FileRef.class) {
            return false;
        }
        UiEntityAttributeContext access = new UiEntityAttributeContext(metaClass, property.getName());
        accessManager.applyRegisteredConstraints(access);
        return access.canView();
    }
}
