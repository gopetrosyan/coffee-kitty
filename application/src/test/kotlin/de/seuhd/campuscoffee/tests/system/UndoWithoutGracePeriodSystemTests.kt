package de.seuhd.campuscoffee.tests.system

import de.seuhd.campuscoffee.domain.model.persistedId
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.test.context.TestPropertySource

/**
 * The system tests for undoing a coffee and reading the undo status after the grace period, with the system clock. The
 * class sets `campus-coffee.consumption.grace-period` to zero, so that the grace period has passed at the next request.
 * If the app did not read this key, the default grace period of 5 minutes would apply. The undo would then succeed,
 * and the test would fail. The acceptance scenarios in `consumption.feature` check the end of the default grace period
 * with the `SettableClock`.
 */
@TestPropertySource(properties = ["campus-coffee.consumption.grace-period=0s"])
class UndoWithoutGracePeriodSystemTests : AbstractSystemTest() {
    @Test
    fun `getting the undo status after adding a coffee with a zero grace period returns no deadline`() {
        val userId = userFixture("maxmustermann").persistedId
        consumptionRequests.addCoffee(userId).requireStatus(200)

        val response = consumptionRequests.retrieveUndoStatus(userId)

        assertThat(response.status).isEqualTo(200)
        assertThat(response.body.undoable).isFalse()
        assertThat(response.body.undoableUntil).isNull()
    }

    @Test
    fun `undoing a coffee with a grace period of zero returns 409 Conflict`() {
        val userId = userFixture("maxmustermann").persistedId
        consumptionRequests.addCoffee(userId).requireStatus(200)

        val response = consumptionRequests.undo(userId)

        assertThat(response.status).isEqualTo(409)
        assertThat(response.error.errorCode).isEqualTo("ConflictException")
        assertThat(consumptionRequests.retrieveConsumption(userId).body.count).isEqualTo(1)
    }
}
