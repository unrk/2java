package com.istore.gui;

/**
 * Any panel that needs to reload its data when you navigate to it.
 * MainFrame calls this when switching between tabs.
 */
public interface RefreshablePanel {
    // Called when the panel becomes visible - reload your data here!
    void refresh();
}
