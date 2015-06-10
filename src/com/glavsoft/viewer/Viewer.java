// Copyright (C) 2010, 2011, 2012, 2013 GlavSoft LLC.
// All rights reserved.
//
//-------------------------------------------------------------------------
// This file is part of the TightVNC software.  Please visit our Web site:
//
//                       http://www.tightvnc.com/
//
// This program is free software; you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by
// the Free Software Foundation; either version 2 of the License, or
// (at your option) any later version.
//
// This program is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
// GNU General Public License for more details.
//
// You should have received a copy of the GNU General Public License along
// with this program; if not, write to the Free Software Foundation, Inc.,
// 51 Franklin Street, Fifth Floor, Boston, MA 02110-1301 USA.
//-------------------------------------------------------------------------
//

package com.glavsoft.viewer;

import com.glavsoft.rfb.protocol.ProtocolSettings;
import com.glavsoft.viewer.cli.Parser;
import com.glavsoft.viewer.swing.*;
import com.google.gct.testing.GhostCloudDevice;
import com.google.gct.testing.launcher.CloudAuthenticator;
import com.google.gct.testing.ui.BlankVncWindowCallback;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.io.IOException;
import java.io.InputStream;
import java.util.jar.Attributes;
import java.util.jar.Manifest;
import java.util.logging.ConsoleHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;

import static com.google.gct.testing.launcher.CloudAuthenticator.getTest;

@SuppressWarnings("serial")
public class Viewer extends JApplet implements Runnable, WindowListener {

  private final KeepAliveThread myKeepAliveThread;
  private final String myConfigurationName;
  private Logger logger;
  private int paramsMask;
  private boolean allowAppletInteractiveConnections;

  private final ConnectionParams connectionParams;
  private String passwordFromParams;
  boolean isSeparateFrame = true;
  boolean isApplet = true;
  private final ProtocolSettings settings;
  private final UiSettings uiSettings;
  private volatile boolean isAppletStopped = false;
  private ConnectionPresenter connectionPresenter;

  public class KeepAliveThread extends Thread {
    private final String cloudProjectId;
    private final String cloudDeviceId;


    private KeepAliveThread(String cloudProjectId, String cloudDeviceId) {
      this.cloudProjectId = cloudProjectId;
      this.cloudDeviceId = cloudDeviceId;
    }

    @Override
    public void run() {
      while (true) {
        try {
          getTest().projects().devices().keepalive(cloudProjectId, cloudDeviceId).execute();
        } catch (Exception e) {
          e.printStackTrace();
        }
        try {
          Thread.sleep(2*60*1000); // 2 minutes
        } catch (InterruptedException e) {
          try {
            getTest().projects().devices().delete(cloudProjectId, cloudDeviceId).execute();
          } catch (Exception exception) {
            exception.printStackTrace();
          }
          return;
        }
      }
    }
  }

  public static class BlankViewer extends JApplet implements Runnable {
    private final GhostCloudDevice myGhostCloudDevice;
    private final String myConfigurationName;
    private final String myProjectId;
    private final String myDeviceId;
    private JFrame blankFrame;
    private WindowListener exitListener;

    public BlankViewer(GhostCloudDevice ghostCloudDevice,
                       String configurationName,
                       String projectId,
                       String deviceId,
                       final BlankVncWindowCallback blankVncWindowCallback) {
      myGhostCloudDevice = ghostCloudDevice;
      myConfigurationName = configurationName;
      myProjectId = projectId;
      myDeviceId = deviceId;
      exitListener = new WindowAdapter() {
        @Override
        public void windowClosing(WindowEvent e) {
          int confirm = JOptionPane.showOptionDialog(blankFrame, "Are you sure you want to close the window? Closing the window will delete the Google Cloud instance.", "Exit Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null, null, null);
          if (confirm == 0) {
            System.out.println("exiting");
            try {
              getTest().projects().devices().delete(myProjectId, myDeviceId).execute();
            }
            catch (Exception exception) {
              exception.printStackTrace();
            }
            blankVncWindowCallback.closedWindowForGhostDevice(myGhostCloudDevice);
            blankFrame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
          }
        }
      };
    }

    @Override
    public void start() {
      super.start();
    }


    @Override
    public void run() {
      blankFrame = new JFrame("Launching Cloud Device");
      blankFrame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
      blankFrame.addWindowListener(exitListener);
      JLabel infoLabel = new JLabel("Launching " + myConfigurationName, SwingConstants.CENTER);
      infoLabel.setPreferredSize(new Dimension(600,100));

      blankFrame.getContentPane().add(infoLabel, BorderLayout.CENTER);

      blankFrame.pack();
      blankFrame.setVisible(true);
    }

    public void closeWindow() {
      blankFrame.removeWindowListener(exitListener);
      blankFrame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
      blankFrame.dispatchEvent(new WindowEvent(blankFrame, WindowEvent.WINDOW_CLOSING));
    }
  }

  public static BlankViewer showBlankViewer(GhostCloudDevice ghostCloudDevice,
                                            String configurationName,
                                            String cloudProjectId,
                                            String deviceId,
                                            BlankVncWindowCallback blankVncWindowCallback) {
    BlankViewer blankViewer = new BlankViewer(ghostCloudDevice, configurationName, cloudProjectId, deviceId, blankVncWindowCallback);
    SwingUtilities.invokeLater(blankViewer);
    return blankViewer;
  }

  public static void showViewer(String[] args, String configurationName, String cloudProjectId, String cloudDeviceId) {
    Parser parser = new Parser();
    ParametersHandler.completeParserOptions(parser);
    parser.parse(args);

    if (parser.isSet(ParametersHandler.ARG_HELP)) {
      printUsage(parser.optionsUsage());
      System.exit(0);
    }

    Viewer viewer = new Viewer(parser, configurationName, cloudProjectId, cloudDeviceId);
    SwingUtilities.invokeLater(viewer);
  }

  public boolean isStillConnected(String deviceId) {
    return true;
  }

  public static void printUsage(String additional) {
    System.out.println("Usage: java -jar (progfilename) [hostname [port_number]] [Options]\n" +
        "    or\n"+
        " java -jar (progfilename) [Options]\n" +
        "    or\n java -jar (progfilename) -help\n    to view this help\n\n" +
        "Where Options are:\n" + additional +
        "\nOptions format: -optionName=optionValue. Ex. -host=localhost -port=5900 -viewonly=yes\n" +
        "Both option name and option value are case insensitive.");
  }

  public Viewer(String configurationName, String cloudProjectId, String cloudDeviceId) {
    myKeepAliveThread = new KeepAliveThread(cloudProjectId, cloudDeviceId);
    myConfigurationName = configurationName;
    logger = Logger.getLogger(getClass().getName());
    connectionParams = new ConnectionParams();
    settings = ProtocolSettings.getDefaultSettings();
    uiSettings = new UiSettings();
  }

  private Viewer(Parser parser, String configurationName, String cloudProjectId, String cloudDeviceId) {
    this(configurationName, cloudProjectId, cloudDeviceId);
    setLoggingLevel(parser.isSet(ParametersHandler.ARG_VERBOSE) ? Level.FINE :
        parser.isSet(ParametersHandler.ARG_VERBOSE_MORE) ? Level.FINER :
            Level.INFO);

    paramsMask = ParametersHandler.completeSettingsFromCLI(parser, connectionParams, settings, uiSettings);
    passwordFromParams = parser.getValueFor(ParametersHandler.ARG_PASSWORD);
    logger.info("TightVNC Viewer version " + ver());
    isApplet = false;
  }

  private void setLoggingLevel(Level levelToSet) {
    final Logger appLogger = Logger.getLogger("com.glavsoft");
    appLogger.setLevel(levelToSet);
    ConsoleHandler ch = null;
    for (Handler h : appLogger.getHandlers()) {
      if (h instanceof ConsoleHandler) {
        ch = (ConsoleHandler) h;
        break;
      }
    }
    if (null == ch) {
      ch = new ConsoleHandler();
      appLogger.addHandler(ch);
    }
//        ch.setFormatter(new SimpleFormatter());
    ch.setLevel(levelToSet);
  }


  @Override
  public void windowClosing(WindowEvent e) {
    System.out.println("windowClosing");
    if (e != null && e.getComponent() != null) {
      final Window w = e.getWindow();
      if (w != null) {
        w.setVisible(false);
        w.dispose();
      }
    }
    closeApp();
  }

  /**
   * Closes App(lication) or stops App(let).
   */
  public void closeApp() {
    System.out.println("closeApp");
    if (connectionPresenter != null) {
      connectionPresenter.cancelConnection();
      logger.info("Connections cancelled.");
    }
    if (isApplet) {
      if ( ! isAppletStopped) {
        logger.severe("Applet is stopped.");
        isAppletStopped  = true;
        repaint();
        stop();
      }
    } else {
      System.exit(0);
    }
  }

  @Override
  public void paint(Graphics g) {
    if ( ! isAppletStopped) {
      super.paint(g);
    } else {
      getContentPane().removeAll();
      g.clearRect(0, 0, getWidth(), getHeight());
      g.drawString("Disconnected", 10, 20);
    }
  }

  @Override
  public void destroy() {
    System.out.println("destroy");
    closeApp();
    super.destroy();
  }

  @Override
  public void init() {
    paramsMask = ParametersHandler.completeSettingsFromApplet(this, connectionParams, settings, uiSettings);
    isSeparateFrame = ParametersHandler.isSeparateFrame;
    passwordFromParams = getParameter(ParametersHandler.ARG_PASSWORD);
    isApplet = true;
    allowAppletInteractiveConnections = ParametersHandler.allowAppletInteractiveConnections;
    repaint();

    try {
      SwingUtilities.invokeAndWait(this);
    } catch (Exception e) {
      logger.severe(e.getMessage());
    }
  }

  @Override
  public void start() {
    super.start();
  }

  private boolean checkJsch() {
    try {
      Class.forName("com.jcraft.jsch.JSch");
      return true;
    } catch (ClassNotFoundException e) {
      return false;
    }
  }

  @Override
  public void run() {
    myKeepAliveThread.start();
    final boolean hasJsch = checkJsch();
    final boolean allowInteractive = allowAppletInteractiveConnections || ! isApplet;
    connectionPresenter = new ConnectionPresenter(hasJsch, allowInteractive);
    SwingViewerWindowFactory viewerWindowFactory = new SwingViewerWindowFactory(isSeparateFrame, isApplet, this);
    connectionPresenter.setConnectionWorkerFactory(new SwingConnectionWorkerFactory(passwordFromParams, connectionPresenter, viewerWindowFactory));
    connectionPresenter.addModel("ConnectionParamsModel", connectionParams);
    connectionPresenter.startConnection(settings, uiSettings, paramsMask, myConfigurationName, myKeepAliveThread);
    String hostName = connectionParams.hostName;
    try {
      //setConnectionInProgress(true);
      connectionPresenter.submitConnection(hostName);
    } catch (WrongParameterException wpe) {
      if (ConnectionPresenter.PROPERTY_HOST_NAME.equals(wpe.getPropertyName())) {
      }
      if (ConnectionPresenter.PROPERTY_RFB_PORT_NUMBER.equals(wpe.getPropertyName())) {
      }
    }
//        final ConnectionView connectionView = new ConnectionView(
//                Viewer.this, // appWindowListener
//                connectionPresenter, hasJsch);
//        connectionPresenter.addView(ConnectionPresenter.CONNECTION_VIEW, connectionView);
//        if (isApplet) {
//            connectionPresenter.addView("AppletStatusStringView", new View() {
//                @Override
//                public void showView() { /*nop*/ }
//                @Override
//                public void closeView() { /*nop*/ }
//                @SuppressWarnings("UnusedDeclaration")
//                public void setMessage(String message) {
//                    Viewer.this.getAppletContext().showStatus(message);
//                }
//            });
//        }
//
//        SwingViewerWindowFactory viewerWindowFactory = new SwingViewerWindowFactory(isSeparateFrame, isApplet, this);
//
//        connectionPresenter.setConnectionWorkerFactory(
//                new SwingConnectionWorkerFactory(connectionView.getFrame(), passwordFromParams, connectionPresenter, viewerWindowFactory));
//
//        connectionPresenter.startConnection(settings, uiSettings, paramsMask);
//
//      connectionView.connectPressed(); //marissamm added


//      setMessage("");
//      Object item = serverNameCombo.getSelectedItem();
//      String hostName = item instanceof ConnectionParams ?
//          ((ConnectionParams) item).hostName :
//          (String) item;
//      try {
//        //setConnectionInProgress(true);
//        presenter.submitConnection(hostName);
//      } catch (WrongParameterException wpe) {
//        if (ConnectionPresenter.PROPERTY_HOST_NAME.equals(wpe.getPropertyName())) {
//          serverNameCombo.requestFocusInWindow();
//        }
//        if (ConnectionPresenter.PROPERTY_RFB_PORT_NUMBER.equals(wpe.getPropertyName())) {
//          serverPortField.requestFocusInWindow();
//        }
//        showConnectionErrorDialog(wpe.getMessage());
//        setConnectionInProgress(false);
//      }
  }

  @Override
  public void windowOpened(WindowEvent e) { /* nop */ }
  @Override
  public void windowClosed(WindowEvent e) { closeApp(); }
  @Override
  public void windowIconified(WindowEvent e) { /* nop */ }
  @Override
  public void windowDeiconified(WindowEvent e) { /* nop */ }
  @Override
  public void windowActivated(WindowEvent e) { /* nop */ }
  @Override
  public void windowDeactivated(WindowEvent e) { /* nop */ }

  public static String ver() {
    final InputStream mfStream = Viewer.class.getClassLoader().getResourceAsStream(
        "META-INF/MANIFEST.MF");
    if (null == mfStream) {
      return "-1";
    }
    try {
      Manifest mf = new Manifest();
      mf.read(mfStream);
      Attributes atts = mf.getMainAttributes();
      return atts.getValue(Attributes.Name.IMPLEMENTATION_VERSION);
    } catch (IOException e) {
      return "-2";
    }
  }

}
