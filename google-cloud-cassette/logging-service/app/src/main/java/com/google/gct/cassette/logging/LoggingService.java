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
package com.google.gct.cassette.logging;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

import com.google.gct.cassette.ir.IR;
import com.google.protobuf.TextFormat;

/**
 * Created by jsjeon on 6/9/15.
 */
public class LoggingService extends AccessibilityService {

  final static String LOG_TAG = LoggingService.class.getPackage().getName();
  final static String LIFECYCLE = LOG_TAG + ".lifecycle";

  @Override
  public void onCreate() {
    Log.d(LIFECYCLE, "initialized");
    super.onCreate();
  }

  @Override
  protected void onServiceConnected() {
    Log.d(LIFECYCLE, "connected");
    super.onServiceConnected();
  }

  @Override
  public boolean onUnbind(Intent intent) {
    Log.d(LIFECYCLE, "unbind");
    return super.onUnbind(intent);
  }

  @Override
  public void onAccessibilityEvent(AccessibilityEvent event) {
    int typ = event.getEventType();
    long t = event.getEventTime();
    IR.UIEvent.Builder eBuilder = IR.UIEvent.newBuilder()
        .setTimestamp(Long.toString(t))
        .setEventType(AccessibilityEvent.eventTypeToString(typ));

    AccessibilityNodeInfo source = event.getSource();
    if (source != null) {
      String src = source.getClassName().toString() + "@" + Math.abs(source.hashCode());
      eBuilder = eBuilder.setEventSource(src);

      IR.UIEventDetail.Builder dBuilder = IR.UIEventDetail.newBuilder();
      String rId = source.getViewIdResourceName();
      if (rId != null) {
        dBuilder = dBuilder.setResourceId(rId);
      }
      CharSequence txt = source.getText();
      if (txt != null) {
        dBuilder = dBuilder.setText(txt.toString());
      }
      dBuilder = dBuilder.setIsChecked(source.isChecked());

      eBuilder.setEventDetail(dBuilder);
    }

    String eMsg = TextFormat.printToString(eBuilder);
    eMsg = eMsg.replace("\n", "<br>").replace("\r\n", "<br>");
    Log.d(LOG_TAG, eMsg);
  }
/*
  @Override
  public boolean onGesture(int gestureId) {
    Log.d(LOG_TAG, "onGesture(" + gestureId + ")");
    return super.onGesture(gestureId);
  }

  @Override
  public boolean onKeyEvent(KeyEvent event) {
    Log.d(LOG_TAG, "onKeyEvent(" + event.toString() + ")");
    return super.onKeyEvent(event);
  }
*/
  @Override
  public void onInterrupt() {
    Log.d(LIFECYCLE, "interrupted");
  }
}
