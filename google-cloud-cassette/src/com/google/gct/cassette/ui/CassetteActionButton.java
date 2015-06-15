package com.google.gct.cassette.ui;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.Presentation;
import com.intellij.openapi.actionSystem.impl.ActionButton;
import com.intellij.openapi.util.IconLoader;
import org.jetbrains.annotations.NotNull;

import java.awt.*;

/**
 * Created by zhaoyan on 6/12/15.
 */
public class CassetteActionButton extends ActionButton {

  public CassetteActionButton(AnAction action, Presentation presentation, String place, @NotNull Dimension minimumSize) {
    super(action, presentation, place, minimumSize);
    updateUi();
  }

  private void updateUi() {
    myPresentation.setDescription("Record and Replay!");
    myPresentation.setIcon(IconLoader.getIcon("icon.png"));
  }
}
