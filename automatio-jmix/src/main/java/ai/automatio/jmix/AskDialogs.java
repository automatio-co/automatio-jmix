package ai.automatio.jmix;

import ai.automatio.vaadin.AutomatioPanel;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import io.jmix.core.AccessManager;
import io.jmix.core.Messages;
import io.jmix.core.MetadataTools;
import io.jmix.core.accesscontext.SpecificOperationAccessContext;
import io.jmix.core.security.AccessDeniedException;
import org.springframework.stereotype.Component;

/** Opens the dialog in which somebody asks. */
@Component("automatio_AskDialogs")
public class AskDialogs {
    /** The name of the specific policy a role needs. */
    public static final String PERMISSION = "automatio.ask";

    private final AutomatioClients clients;
    private final RecordText recordText;
    private final MetadataTools metadataTools;
    private final Messages messages;
    private final AccessManager accessManager;

    public AskDialogs(AutomatioClients clients, RecordText recordText, MetadataTools metadataTools, Messages messages,
                      AccessManager accessManager) {
        this.clients = clients;
        this.recordText = recordText;
        this.metadataTools = metadataTools;
        this.messages = messages;
        this.accessManager = accessManager;
    }

    /** Whether the current user has the permission {@value #PERMISSION}. */
    public boolean isPermitted() {
        SpecificOperationAccessContext access = new SpecificOperationAccessContext(PERMISSION);
        accessManager.applyRegisteredConstraints(access);
        return access.isPermitted();
    }

    /** Opens the dialog for a record. */
    public Dialog open(Object entity) {
        return open(metadataTools.getInstanceName(entity), recordText.of(entity));
    }

    /**
     * Opens the dialog for a text of your own.
     *
     * @param name  for the title
     * @param about goes along with each question; the person sees it and can change it
     */
    public Dialog open(String name, String about) {
        if (!isPermitted()) {
            throw new AccessDeniedException("specific", PERMISSION);
        }
        TextArea along = new TextArea(text("about"), about, "");
        along.setWidthFull();
        along.setMaxHeight("12em");

        AutomatioPanel panel = new AutomatioPanel(clients::client);
        panel.setTexts(new AutomatioPanel.Texts(text("question"), text("ask"), text("working"), text("failed"), text("note")));
        panel.setContext(along::getValue);

        VerticalLayout content = new VerticalLayout(along, panel);
        content.setPadding(false);
        Dialog dialog = new Dialog(messages.formatMessage(AskDialogs.class, "ask.title", name), content);
        dialog.setWidth("50em");
        dialog.setMaxWidth("100%");
        dialog.setResizable(true);
        dialog.setDraggable(true);
        dialog.setCloseOnOutsideClick(false);
        dialog.getFooter().add(new Button(text("close"), click -> dialog.close()));
        dialog.open();
        return dialog;
    }

    private String text(String key) {
        return messages.getMessage(AskDialogs.class, "ask." + key);
    }
}
