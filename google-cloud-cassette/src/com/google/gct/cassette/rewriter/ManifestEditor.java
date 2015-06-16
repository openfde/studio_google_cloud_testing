/*
 * Copyright (C) 2015 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.google.gct.cassette.rewriter;

import brut.directory.Directory;
import brut.directory.DirectoryException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.*;
import java.io.IOException;
import java.io.OutputStream;

/**
 * Created by jsjeon on 6/16/15.
 */
public class ManifestEditor extends XMLEditor {
  final static String MANIFEST = "AndroidManifest.xml";
  protected final static String ADR_NS = "http://schemas.android.com/apk/res/android";

  // element names
  final static String ROOT = "/manifest";
  final static String APP = "/application";
  final static String SRV = "service";
  final static String IFT = "intent-filter";
  final static String META = "meta-data";

  // attributes
  final static String ACT = "action";
  final static String NAME = "android:name";
  final static String ASRV = "android.accessibilityservice";

  final static String SRV_NAME = "com.google.gct.cassette.logging.LoggingService";

  Directory appDir;

  public ManifestEditor(Directory appDir) {
    this.appDir = appDir;
  }

  /**
   * add <service/> declaration into AndroidManifest
   * @throws RewriterException
   */
  protected void addServiceDecl() throws RewriterException {
    if (!hasManifest()) {
      throw new RewriterException("can't find " + MANIFEST);
    }

    DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
    dbf.setNamespaceAware(true);
    try {
      DocumentBuilder builder = dbf.newDocumentBuilder();
      Document doc = builder.parse(appDir.getFileInput(MANIFEST));

      XPathFactory xf = XPathFactory.newInstance();
      XPath xp = xf.newXPath();
      XPathExpression xe = xp.compile(ROOT + APP);
      Node appNode = (Node) xe.evaluate(doc, XPathConstants.NODE);
      appNode.appendChild(createServiceDecl(doc));

      OutputStream os = appDir.getFileOutput(MANIFEST);
      os.write(transformDocument(doc));
      os.flush();
      os.close();
    } catch (ParserConfigurationException pe) {
      throw new RewriterException(pe.toString());
    } catch (DirectoryException de) {
      throw new RewriterException(de.toString());
    } catch (SAXException se) {
      throw new RewriterException(se.toString());
    } catch (IOException ie) {
      throw new RewriterException(ie.toString());
    } catch (XPathExpressionException xe) {
      throw new RewriterException(xe.toString());
    }
  }

  /**
   * true if the unpacked apk has AndroidManifest
   * @return
   */
  protected boolean hasManifest() {
    return appDir.containsFile(MANIFEST);
  }

  /**
   * create <service/> element
   * @param doc
   * @return
   */
  private Element createServiceDecl(Document doc) {
    Element srv = doc.createElement(SRV);
    srv.setAttribute(NAME, SRV_NAME);
    srv.setAttribute("android:label", "CASSETTE UI Logging");
    srv.setAttribute("android:permission", "android.permission.BIND_ACCESSIBILITY_SERVICE");

    Element ift = doc.createElement(IFT);
    Element act = doc.createElement(ACT);
    act.setAttribute(NAME, ASRV+".AccessibilityService");
    ift.appendChild(act);
    srv.appendChild(ift);

    Element meta = doc.createElement(META);
    meta.setAttribute(NAME, ASRV);
    meta.setAttribute("android:resource", "@xml/"+ResourceEditor.SRV_META);
    srv.appendChild(meta);

    return srv;
  }

  /**
   * find package name inside AndroidManifest
   * @param appDir
   * @return
   * @throws RewriterException
   */
  public static String findPackage(Directory appDir) throws RewriterException {
    String pkg = "";

    DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
    dbf.setNamespaceAware(true);
    try {
      DocumentBuilder builder = dbf.newDocumentBuilder();
      Document doc = builder.parse(appDir.getFileInput(MANIFEST));

      XPathFactory xf = XPathFactory.newInstance();
      XPath xp = xf.newXPath();
      XPathExpression xe = xp.compile(ROOT + "/@package");
      pkg = (String) xe.evaluate(doc, XPathConstants.STRING);
    } catch (ParserConfigurationException pe) {
      throw new RewriterException(pe.toString());
    } catch (DirectoryException de) {
      throw new RewriterException(de.toString());
    } catch (SAXException se) {
      throw new RewriterException(se.toString());
    } catch (IOException ie) {
      throw new RewriterException(ie.toString());
    } catch (XPathExpressionException xe) {
      throw new RewriterException(xe.toString());
    }

    return pkg;
  }

}
