package ch.metzenthin.svm.ui.view;

import ch.metzenthin.svm.ui.componentmodel.TableModel;
import ch.metzenthin.svm.ui.components.KursanmeldungListPanel;
import java.awt.event.ActionListener;

/**
 * @author Hans Stamm
 */
public class KursanmeldungListView
    extends AbstractCreateOrUpdateOrDeleteListPanelView<KursanmeldungListPanel> {

  public KursanmeldungListView(
      TableModel<?, ?> tableModel, String title, ActionListener closeListener) {
    super(tableModel, new KursanmeldungListPanel(title), false, closeListener);
  }
}
