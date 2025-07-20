package com.burkido.inbox.presentation.components

/**
 * Represents the different content types that can be displayed in the InboxTopBar.
 * This enum makes it easier to add more content types in the future.
 */
enum class TopBarContentType {
    /**
     * Default mode showing the title and new chat button
     */
    DEFAULT,
    
    /**
     * Selection mode showing selection controls (delete, select all, etc.)
     */
    SELECTION,
    
    // Add more content types here in the future as needed
    // For example: SEARCH, FILTER, etc.
}