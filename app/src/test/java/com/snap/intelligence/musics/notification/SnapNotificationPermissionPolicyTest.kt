package com.snap.intelligence.musics.notification

import org.junit.Assert.assertEquals
import org.junit.Test

class SnapNotificationPermissionPolicyTest {
    @Test fun firstDenialAllowsAnotherRequest() {
        assertEquals(SnapNotificationPermissionPolicy.NextStep.REQUEST, SnapNotificationPermissionPolicy.afterResult(false, 0).nextStep)
    }

    @Test fun secondDenialStopsFurtherRequestsWithoutShowingSettings() {
        val result = SnapNotificationPermissionPolicy.afterResult(false, 1)
        assertEquals(2, result.denials)
        assertEquals(SnapNotificationPermissionPolicy.NextStep.NONE, result.nextStep)
    }

    @Test fun onlyTheFirstDenialTriggersTheHomeRetry() {
        assertEquals(true, SnapNotificationPermissionPolicy.shouldRequestAtHome(1, false))
        assertEquals(false, SnapNotificationPermissionPolicy.shouldRequestAtHome(0, false))
        assertEquals(false, SnapNotificationPermissionPolicy.shouldRequestAtHome(2, false))
    }

    @Test fun systemRationaleRecoversAFirstDenialWhoseSplashCallbackArrivedLate() {
        assertEquals(true, SnapNotificationPermissionPolicy.shouldRequestAtHome(0, true))
    }

    @Test fun launchDoesNotAskAgainAfterTwoDenials() {
        assertEquals(true, SnapNotificationPermissionPolicy.shouldRequestAtLaunch(0))
        assertEquals(true, SnapNotificationPermissionPolicy.shouldRequestAtLaunch(1))
        assertEquals(false, SnapNotificationPermissionPolicy.shouldRequestAtLaunch(2))
    }

    @Test fun inFlightRequestPreventsASecondSystemPrompt() {
        assertEquals(true, SnapNotificationPermissionPolicy.canLaunchRequest(false, true))
        assertEquals(false, SnapNotificationPermissionPolicy.canLaunchRequest(true, true))
        assertEquals(false, SnapNotificationPermissionPolicy.canLaunchRequest(false, false))
    }

    @Test fun splashDefersHomeNavigationUntilTheFirstPermissionResultArrives() {
        assertEquals(true, SnapNotificationPermissionPolicy.shouldDeferHomeNavigation(true))
        assertEquals(false, SnapNotificationPermissionPolicy.shouldDeferHomeNavigation(false))
    }

    @Test fun grantResetsDenialCount() {
        val result = SnapNotificationPermissionPolicy.afterResult(true, 2)
        assertEquals(0, result.denials)
        assertEquals(SnapNotificationPermissionPolicy.NextStep.GRANTED, result.nextStep)
    }
}
