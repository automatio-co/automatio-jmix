package ai.automatio.jmix;

import io.jmix.core.Messages;
import io.jmix.flowui.action.ActionType;
import io.jmix.flowui.action.list.SecuredListDataComponentAction;
import org.springframework.beans.factory.annotation.Autowired;

/** Asks about the selected row of a grid: {@code <action id="ask" type="automatio_ask"/>}. */
@ActionType(AskAction.ID)
public class AskAction extends SecuredListDataComponentAction<AskAction, Object> {
    public static final String ID = "automatio_ask";

    private AskDialogs dialogs;

    public AskAction() {
        this(ID);
    }

    public AskAction(String id) {
        super(id);
    }

    @Autowired
    void setDialogs(AskDialogs dialogs) {
        this.dialogs = dialogs;
        refreshState();
    }

    @Autowired
    void setMessages(Messages messages) {
        setText(messages.getMessage(AskAction.class, "ask.action"));
    }

    @Override
    protected void setVisibleInternal(boolean visible) {
        super.setVisibleInternal(visible && (dialogs == null || dialogs.isPermitted()));
    }

    @Override
    public void execute() {
        checkTarget();
        Object selected = target.getSingleSelectedItem();
        if (selected != null) {
            dialogs.open(selected);
        }
    }
}
