// IForwardBinder.aidl
package com.yaoyue.smsforward;

// Declare any non-default types here with import statements

interface IForwardBinder {
    /**
     * Demonstrates some basic types that you can use as parameters
     * and return values in AIDL.
     */
    boolean isRunning();
    void start();
    void stop();
}