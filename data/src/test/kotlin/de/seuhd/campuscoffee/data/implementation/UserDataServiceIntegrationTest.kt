package de.seuhd.campuscoffee.data.implementation

import de.seuhd.campuscoffee.data.integration.AbstractDataIntegrationTest
import de.seuhd.campuscoffee.domain.exceptions.DataConstraintException
import de.seuhd.campuscoffee.domain.model.persistedId
import de.seuhd.campuscoffee.domain.ports.data.UserDataService
import de.seuhd.campuscoffee.domain.tests.TestFixtures
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

/**
 * The integration tests of [UserDataServiceImpl] against PostgreSQL.
 * [AbstractDataIntegrationTest] cleans the database before each test,
 * and each test stores a regular user with the email address under test.
 */

class UserDataServiceIntegrationTest : AbstractDataIntegrationTest() {
    @Autowired
    private lateinit var userDataService: UserDataService

    @Test
    fun `upsert stores an email address with 3 characters`() {
        val emailAddress = "a@b"
        val user = TestFixtures.regularUser().copy(emailAddress = emailAddress)

        val saved = userDataService.upsert(user)
        val reloaded = userDataService.getById(saved.persistedId)

        assertThat(reloaded.emailAddress).isEqualTo(emailAddress)
    }

    @Test
    fun `upsert stores an email address with 254 characters`() {
        val emailAddress = "a".repeat(252) + "@b"
        val user = TestFixtures.regularUser().copy(emailAddress = emailAddress)

        val saved = userDataService.upsert(user)
        val reloaded = userDataService.getById(saved.persistedId)

        assertThat(reloaded.emailAddress).isEqualTo(emailAddress)
    }

    @Test
    fun `upsert throws DataConstraintException for an email address with 2 characters`() {
        val emailAddress = "@b"
        val user = TestFixtures.regularUser().copy(emailAddress = emailAddress)

        assertThatThrownBy { userDataService.upsert(user) }
            .isInstanceOf(DataConstraintException::class.java)
    }

    @Test
    fun `upsert throws DataConstraintException for an email address with 255 characters`() {
        val emailAddress = "a".repeat(253) + "@b"
        val user = TestFixtures.regularUser().copy(emailAddress = emailAddress)

        assertThatThrownBy { userDataService.upsert(user) }
            .isInstanceOf(DataConstraintException::class.java)
    }
}
