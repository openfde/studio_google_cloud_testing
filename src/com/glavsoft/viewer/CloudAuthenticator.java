package com.glavsoft.viewer;/*
 * Copyright (C) 2014 The Android Open Source Project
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

//package com.glavsoft.viewer;
//
//import com.google.api.client.auth.oauth2.Credential;
//import com.google.api.client.googleapis.GoogleUtils;
//import com.google.api.client.http.HttpTransport;
//import com.google.api.client.http.javanet.NetHttpTransport;
//import com.google.api.client.json.jackson2.JacksonFactory;
//import com.google.api.services.storage.Storage;
//import com.google.api.services.testing.Testing;
//import com.google.api.services.testing.model.AndroidDeviceCatalog;
//import com.google.gct.login.GoogleLogin;
//
//import java.io.IOException;
//
//public class CloudAuthenticator {
//
//  /** Global instance of the HTTP transport. */
//  private static HttpTransport httpTransport;
//
//  private static Credential credential;
//
//
//  private static Testing test;
//
//
//  public static Testing getTest() {
//    prepareCredential();
//    if (test == null) {
//      test = new Testing.Builder(httpTransport, JacksonFactory.getDefaultInstance(), credential)
//        //.setRootUrl("https://localhost:8443") // marissa local\
//        .setRootUrl("https://testing.googleapis.com")
//        .build();
//    }
//    return test;
//  }
//
//  public static AndroidDeviceCatalog getAndroidDeviceCatalog() {
//    try {
//      return getTest().testEnvironmentCatalog().get("ANDROID").execute().getAndroidDeviceCatalog();
//    }
//    catch (IOException e) {
//      throw new RuntimeException("Error retrieving android device catalog", e);
//    }
//  }
//
//  private static void prepareCredential() {
//    if (httpTransport == null) {
//      httpTransport = createHttpTransport();
//    }
//    if (credential == null) {
//      if (!authorize()) {
//        throw new RuntimeException("Failed to authorize in Google Cloud!");
//      }
//      credential = GoogleLogin.getInstance().getCredential();
//    }
//  }
//
//  private static HttpTransport createHttpTransport() {
//    try {
//      NetHttpTransport.Builder httpTransportBuilder =
//        new NetHttpTransport.Builder().trustCertificates(GoogleUtils.getCertificateTrustStore());
//
//      if (true){
//        httpTransportBuilder.doNotValidateCertificate();
//      }
//
//      NetHttpTransport httpTransport = httpTransportBuilder.build();
//
//
//      return httpTransport;
//      //return GoogleNetHttpTransport.newTrustedTransport();
//    } catch (Exception e) {
//      System.err.println(e.getMessage());
//      throw new RuntimeException("Failed to acquire HTTP transport for Google Cloud Storage!");
//    }
//  }
//
//  /**
//   * Authorizes the installed application to access user's protected data.
//   */
//  public static boolean authorize() {
//    final GoogleLogin googleLogin = GoogleLogin.getInstance();
//    Credential credential = googleLogin.getCredential();
//    if (credential == null) {
//      googleLogin.logIn();
//      credential = googleLogin.getCredential();
//      if (credential == null) {
//        return false;
//      }
//    }
//    return true;
//  }
//
//}
