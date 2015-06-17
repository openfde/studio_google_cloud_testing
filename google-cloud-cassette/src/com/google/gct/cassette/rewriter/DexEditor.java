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
import com.android.dex.Dex;
import com.android.dx.merge.CollisionPolicy;
import com.android.dx.merge.DexMerger;
import org.jetbrains.android.util.AndroidCommonUtils;

import java.io.IOException;
import java.io.OutputStream;

/**
 * Created by jsjeon on 6/16/15.
 */
public class DexEditor {

  // dex file of the logging service
  final static String SDEX = "service.dex";

  Directory appDir;

  public DexEditor(Directory appDir) {
    this.appDir = appDir;
  }

  /**
   * merge classes.dex of the app under test with service.dex of the logging service
   * @throws RewriterException
   */
  protected void mergeServiceDex() throws RewriterException {
    try {
      Dex dex_org = new Dex(appDir.getFileInput(AndroidCommonUtils.CLASSES_FILE_NAME));

      ClassLoader cl = this.getClass().getClassLoader();
      Dex dex_srv = new Dex(cl.getResourceAsStream(SDEX));

      DexMerger merger = new DexMerger(dex_org, dex_srv, CollisionPolicy.KEEP_FIRST);
      Dex dex_merged = merger.merge();

      OutputStream os = appDir.getFileOutput(AndroidCommonUtils.CLASSES_FILE_NAME);
      dex_merged.writeTo(os);
      os.flush();
      os.close();
    } catch (DirectoryException de) {
      throw new RewriterException(de.toString());
    } catch (IOException ie) {
      throw new RewriterException(ie.toString());
    }
  }

}
