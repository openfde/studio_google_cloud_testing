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

import org.w3c.dom.Document;

import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.StringWriter;
import java.io.Writer;

/**
 * Created by jsjeon on 6/16/15.
 */
public abstract class XMLEditor {

  /**
   * transforms the given Document to a byte array
   * @param doc
   * @return byte array
   */
  protected byte[] transformDocument(Document doc) {
    try {
      Transformer tf = TransformerFactory.newInstance().newTransformer();
      tf.setOutputProperty(OutputKeys.ENCODING, "utf-8");
      tf.setOutputProperty(OutputKeys.INDENT, "yes");
      Writer out = new StringWriter();
      tf.transform(new DOMSource(doc), new StreamResult(out));
      return out.toString().getBytes();
    } catch (TransformerConfigurationException tce) {
      System.err.println(tce.toString());
      return new byte [0];
    } catch (TransformerException te) {
      System.err.println(te.toString());
      return new byte [0];
    }
  }

}
