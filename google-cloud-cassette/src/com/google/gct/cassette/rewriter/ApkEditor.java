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

import brut.androlib.Androlib;
import brut.androlib.AndrolibException;
import brut.androlib.ApkDecoder;
import brut.common.BrutException;
import brut.directory.Directory;
import brut.directory.DirectoryException;
import brut.directory.FileDirectory;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;

/**
 * Created by jsjeon on 6/16/15.
 */
public class ApkEditor {

  final static String SUFFIX_unsigned = "_unsigned";
  final static String SUFFIX_signed = "_signed";
  final static String SUFFIX_aligned = "_aligned";
  final static String SUFFIX_final = "_instrumented";

  // app under test (name)
  String apkName;
  // directory to be unpakced
  File outDir;
  // directory containing unpacked contents
  Directory appDir;

  public ApkEditor(String apkName) {
    this.apkName = apkName;
    outDir = null;
    appDir = null;
  }

  /**
   * rewrite the given apk under test
   * @throws RewriterException
   */
  public File rewrite() throws RewriterException {
    if (apkName == null) {
      throw new RewriterException("input apk is not set");
    }

    unpack();
    addServiceDecl();
    createServiceMetadata();
    mergeServiceDex();
    File unsignedApk = repack();
    File unalignedApk = signApk(unsignedApk);
    File alignedApk = alignApk(unalignedApk);

    if (!unsignedApk.delete()) {
      System.err.println("fail to delete " + unsignedApk.toString());
    }
    if (!unalignedApk.delete()) {
      System.err.println("fail to delete " + unalignedApk.toString());
    }
    File finalApk = new File(apkName + SUFFIX_final + ".apk");
    if (!alignedApk.renameTo(finalApk)) {
      System.err.println("fail to rename " + alignedApk.toString());
      return alignedApk;
    }
    return finalApk;
  }

  /**
   * unpack the apk under test
   * @throws RewriterException
   */
  private void unpack() throws RewriterException {
    ApkDecoder decoder = new ApkDecoder();
    File apkFile = new File(apkName);
    outDir = new File(apkName+".out");

    RewriterException re = null;
    try {
      decoder.setApkFile(apkFile);
      decoder.setOutDir(outDir);
      decoder.setDecodeSources((short) 0); // raw classes.dex

      decoder.decode();

      appDir = new FileDirectory(outDir);
    } catch (AndrolibException ae) {
      re = new RewriterException(ae.toString());
    } catch (DirectoryException de) {
      re = new RewriterException(de.toString());
    } catch (IOException ie) {
      re = new RewriterException(ie.toString());
    }

    if (re != null) {
      appDir = null;
      throw re;
    }
  }

  /**
   * add service declaration to AndroidManifest
   * @throws RewriterException
   */
  private void addServiceDecl() throws RewriterException {
    ManifestEditor manifestEditor = new ManifestEditor(appDir);
    manifestEditor.addServiceDecl();
  }

  /**
   * create meta-data for the logging service
   * @throws RewriterException
   */
  private void createServiceMetadata() throws RewriterException {
    ResourceEditor rsrcEditor = new ResourceEditor(appDir);
    rsrcEditor.createServiceMetadata();
  }


  /**
   * merge the logging service's service.dex with the app under test
   * @throws RewriterException
   */
  private void mergeServiceDex() throws RewriterException {
    DexEditor dexEditor = new DexEditor(appDir);
    dexEditor.mergeServiceDex();
  }

  /**
   * repack the instrumented app
   * @return
   * @throws RewriterException
   */
  private File repack() throws RewriterException {
    if (appDir == null) {
      throw new RewriterException("never unpacked before");
    }
    Androlib builder = new Androlib();
    File instrumentedApk = new File(apkName + SUFFIX_unsigned + ".apk");
    try {
      builder.build(outDir, instrumentedApk);
    } catch (BrutException be) {
      throw new RewriterException(be.toString());
    }
    try {
      FileUtils.deleteDirectory(outDir);
    } catch (IOException ie) {
      throw new RewriterException(ie.toString());
    }

    return instrumentedApk;
  }

  /**
   * sign the instrumented app
   * @param unsignedApk
   * @return
   */
  private File signApk(File unsignedApk) {
    ClassLoader cl = this.getClass().getClassLoader();
    String signapk = cl.getResource("signapk.jar").getFile().toString();
    String x509pem = cl.getResource("platform.x509.pem").getFile().toString();
    String pk8 = cl.getResource("platform.pk8").getFile().toString();

    File signedApk = new File(apkName + SUFFIX_signed + ".apk");

    ProcessBuilder pb = new ProcessBuilder("java", "-jar", signapk,
                                           x509pem, pk8, unsignedApk.toString(), signedApk.toString());
    /* Java 7
    pb.redirectOutput(ProcessBuilder.Redirect.INHERIT);
    pb.redirectError(ProcessBuilder.Redirect.INHERIT);
    */
    try {
      pb.directory(unsignedApk.getParentFile());

      Process p = pb.start();
      p.waitFor();
    } catch (IOException ie) {
      System.err.println(ie.toString());
    } catch (InterruptedException ie) {
      System.err.println(ie.toString());
    }

    return signedApk;
  }

  /**
   * align the instrumented app
   * @param unalignedApk
   * @return
   */
  private File alignApk(File unalignedApk) {
    File alignedApk = new File(apkName + SUFFIX_aligned + ".apk");
    ProcessBuilder pb = new ProcessBuilder("zipalign", "-v", "4",
                                           unalignedApk.toString(), alignedApk.toString());
    /* Java 7
    pb.redirectOutput(ProcessBuilder.Redirect.INHERIT);
    pb.redirectError(ProcessBuilder.Redirect.INHERIT);
    */
    try {
      pb.directory(unalignedApk.getParentFile());

      Process p = pb.start();
      p.waitFor();
    } catch (IOException ie) {
      System.err.println(ie.toString());
    } catch (InterruptedException ie) {
      System.err.println(ie.toString());
    }

    return alignedApk;
  }

}
