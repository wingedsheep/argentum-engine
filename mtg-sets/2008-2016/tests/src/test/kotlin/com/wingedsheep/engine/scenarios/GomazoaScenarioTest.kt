package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.zen.cards.Gomazoa
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Gomazoa — "{T}: Put this creature and each creature it's blocking on top of their owners'
 * libraries, then those players shuffle."
 *
 * The creatures it's blocking are read live while Gomazoa is on the battlefield, and as
 * last-known information once it has left before the ability resolves.
 */
class GomazoaScenarioTest : ScenarioTestBase() {

    private val gomazoaAbilityId = Gomazoa.activatedAbilities.first().id

    /** The opponent attacks with Bears and Lions; Gomazoa blocks the Bears. Gomazoa's controller holds priority. */
    private fun blockingGomazoa() = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, "Gomazoa")
        .withLandsOnBattlefield(1, "Island", 1)
        .withCardInHand(1, "Unsummon")
        .withCardOnBattlefield(2, "Grizzly Bears")
        .withCardOnBattlefield(2, "Savannah Lions")
        .withCardInLibrary(1, "Island")
        .withCardInLibrary(2, "Forest")
        .withActivePlayer(2)
        .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        .build()
        .also { game ->
            game.declareAttackers(mapOf("Grizzly Bears" to 1, "Savannah Lions" to 1))
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Gomazoa" to listOf("Grizzly Bears"))).error shouldBe null
            if (game.state.priorityPlayerId == game.player2Id) game.passPriority().error shouldBe null
            withClue("still in declare blockers with Gomazoa's controller holding priority") {
                game.state.step shouldBe Step.DECLARE_BLOCKERS
                game.state.priorityPlayerId shouldBe game.player1Id
            }
        }

    private fun ScenarioTestBase.TestGame.activateGomazoa() {
        val gomazoa = findPermanent("Gomazoa")!!
        val result = execute(ActivateAbility(playerId = player1Id, sourceId = gomazoa, abilityId = gomazoaAbilityId))
        withClue("${result.error}") { result.error shouldBe null }
    }

    init {
        test("puts itself and the creature it's blocking into their owners' libraries, sparing other attackers") {
            val game = blockingGomazoa()
            game.activateGomazoa()
            game.resolveStack()

            game.findPermanent("Gomazoa") shouldBe null
            game.findPermanent("Grizzly Bears") shouldBe null
            game.findCardsInLibrary(1, "Gomazoa") shouldHaveSize 1
            game.findCardsInLibrary(2, "Grizzly Bears") shouldHaveSize 1
            game.findPermanent("Savannah Lions") shouldNotBe null
        }

        test("if Gomazoa leaves before the ability resolves, the creature it was blocking still goes to the library") {
            val game = blockingGomazoa()
            game.activateGomazoa()
            val gomazoa = game.findPermanent("Gomazoa")!!
            game.castSpell(1, "Unsummon", gomazoa).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
            game.resolveStack()

            game.findCardsInHand(1, "Gomazoa") shouldHaveSize 1
            game.findCardsInLibrary(1, "Gomazoa") shouldHaveSize 0
            game.findPermanent("Grizzly Bears") shouldBe null
            game.findCardsInLibrary(2, "Grizzly Bears") shouldHaveSize 1
            game.findPermanent("Savannah Lions") shouldNotBe null
        }

        test("when not blocking, only Gomazoa is put into its owner's library") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Gomazoa")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.activateGomazoa()
            game.resolveStack()

            game.findCardsInLibrary(1, "Gomazoa") shouldHaveSize 1
            game.findPermanent("Grizzly Bears") shouldNotBe null
        }
    }
}
