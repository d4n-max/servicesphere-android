package com.servicesphere.handyman

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HandymanPackTest {
    @Test fun `minor plumbing template includes editable checklist and photo requirements`() {
        val template = HandymanMaintenancePack.template("minor_plumbing_repair")!!
        assertEquals("Minor plumbing repair", template.defaultTitle)
        assertEquals(9, template.checklist.size)
        assertTrue(template.photoRequirements.contains("Final leak test"))
    }

    @Test fun `common items never provide a price`() {
        assertTrue(HandymanMaintenancePack.commonLineItems.all { it.defaultUnitPrice == null })
    }
}
