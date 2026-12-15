package com.vknxworks.callctrl.ui.nav

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigatorTest {
    @Test fun popsOnlyAPushedScreenThatHasArrived() {
        assertTrue(Navigator.shouldPop(hasPrevious = true, currentResumed = true))
    }

    @Test fun neverPopsTheRootScreen() {
        assertFalse(Navigator.shouldPop(hasPrevious = false, currentResumed = true))
    }

    @Test fun ignoresASecondBackWhileTheScreenIsStillChanging() {
        assertFalse(Navigator.shouldPop(hasPrevious = true, currentResumed = false))
    }
}
