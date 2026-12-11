package com.snap.intelligence.musics.runtime

import org.junit.Assert.assertEquals
import org.junit.Test

class SnapUserSegmentHelperTest {
    @Test fun missingAndOrganicReferrersStayOrganic() {
        assertEquals("organic", SnapUserSegmentHelper.segmentForRefer(""))
        assertEquals("organic", SnapUserSegmentHelper.segmentForRefer("utm_source=organic"))
    }

    @Test fun paidReferrerSelectsPaid() {
        assertEquals("paid", SnapUserSegmentHelper.segmentForRefer("utm_source=facebook"))
    }
}
