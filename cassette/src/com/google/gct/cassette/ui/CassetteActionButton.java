package com.google.gct.cassette.ui;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.Presentation;
import com.intellij.openapi.actionSystem.impl.ActionButton;
import org.jetbrains.annotations.NotNull;

import java.awt.*;

/**
 * Created by zhaoyan on 6/12/15.
 */
public class CassetteActionButton extends ActionButton {

  private final static String SHOW_GOOGLE_CLOUD_TESTING_CASSETTE_BUTTON_PROPERTY = "show.google.cloud.testing.cassette.button";

  public CassetteActionButton(AnAction action, Presentation presentation, String place, @NotNull Dimension minimumSize) {
    super(action, presentation, place, minimumSize);

    boolean showTestingButton = Boolean.getBoolean(SHOW_GOOGLE_CLOUD_TESTING_CASSETTE_BUTTON_PROPERTY);
    if(!showTestingButton) {
      setVisible(false);
      return;
    }

    updateUi();
  }

  private void updateUi() {
    myPresentation.setDescription("Hi Google Cloud Testing!");
    myPresentation.setIcon(AllIcons.Actions.Checked);
  }
}
