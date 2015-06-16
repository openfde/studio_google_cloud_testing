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
import brut.directory.PathNotExist;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.OutputStream;

/**
 * Created by jsjeon on 6/16/15.
 */
public class ResourceEditor extends XMLEditor {
  final static String RES = "res";
  final static String XML = "xml";

  protected final static String SRV_META = "cassette_service";

  // .../app
  Directory appDir;
  // .../app/res
  Directory resDir;
  // .../app/res/xml
  Directory xmlDir;

  public ResourceEditor(Directory appDir) {
    this.appDir = appDir;
  }

  /**
   * create meta-data for the logging service
   * @throws RewriterException
   */
  protected void createServiceMetadata() throws RewriterException {
    setRes();
    setXml();
    Document metadata = generateMetadata();
    try {
      OutputStream os = xmlDir.getFileOutput(SRV_META + ".xml");
      os.write(transformDocument(metadata));
      os.flush();
      os.close();
    } catch (DirectoryException de) {
      throw new RewriterException(de.toString());
    } catch (IOException ie) {
      throw new RewriterException(ie.toString());
    }
  }

  /**
   * get a path to dirName/ under base/
   * if not exists, create dirName/ under base/
   * @param base
   * @param dirName
   * @return
   * @throws RewriterException
   */
  protected Directory getOrCreateDir(Directory base, String dirName) throws RewriterException {
    Directory sub = null;
    if (base.containsDir(dirName)) {
      try {
        sub = base.getDir(dirName);
      } catch (PathNotExist pe) {
        throw new RewriterException(pe.toString());
      }
    } else {
      try {
        sub = base.createDir(dirName);
      } catch (DirectoryException de) {
        throw new RewriterException(de.toString());
      }
    }
    return sub;
  }

  /**
   * get (or create) res/ folder
   * @throws RewriterException
   */
  private void setRes() throws RewriterException {
    if (appDir != null) {
      resDir = getOrCreateDir(appDir, RES);
    }
  }

  /**
   * get (or create) xml/ folder
   * @throws RewriterException
   */
  private void setXml() throws RewriterException {
    if (resDir != null) {
      xmlDir = getOrCreateDir(resDir, XML);
    }
  }

  /**
   * generate a document that includes <accessibility-service/> element
   * @return
   * @throws RewriterException
   */
  private Document generateMetadata() throws RewriterException {
    DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
    dbf.setNamespaceAware(true);
    Document doc = null;
    try {
      DocumentBuilder builder = dbf.newDocumentBuilder();
      doc = builder.newDocument();
    } catch (ParserConfigurationException pe) {
      throw new RewriterException(pe.toString());
    }
    Element root = doc.createElement("accessibility-service");
    root.setAttribute("xmlns:android", ManifestEditor.ADR_NS);
    root.setAttribute("android:accessibilityEventTypes", "typeAllMask");
    root.setAttribute("android:accessibilityFlags", "flagReportViewIds");
    root.setAttribute("android:accessibilityFeedbackType", "feedbackGeneric");
    root.setAttribute("android:canRetrieveWindowContent","true");
    root.setAttribute("android:packageNames", ManifestEditor.findPackage((appDir)));
    doc.appendChild(root);
    return doc;
  }

}
