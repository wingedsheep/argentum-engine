package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Umbra Mystic (ROE #52) — "Auras attached to permanents you control have umbra armor." The group
 * is scoped by the *host's* controller, not the Aura's, and the host's control is read through
 * projection: pins the grant on your own and an opponent's Aura on your creature, its absence on
 * your Aura on an opponent's creature, that it follows a host you've stolen, and that the granted
 * armor actually saves the creature from a destroy spell.
 */
class UmbraMysticScenarioTest : ScenarioTestBase() {

    init {
        test("grants umbra armor by the host's controller, not the Aura's") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Umbra Mystic")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Savannah Lions")
                .withCardAttachedTo(1, "Holy Strength", "Grizzly Bears")
                .withCardAttachedTo(2, "Pacifism", "Grizzly Bears")
                .withCardAttachedTo(1, "Unholy Strength", "Savannah Lions")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val projected = game.state.projectedState
            withClue("your Aura on your creature") {
                projected.hasKeyword(game.findPermanent("Holy Strength")!!, Keyword.UMBRA_ARMOR) shouldBe true
            }
            withClue("an opponent's Aura on your creature") {
                projected.hasKeyword(game.findPermanent("Pacifism")!!, Keyword.UMBRA_ARMOR) shouldBe true
            }
            withClue("your Aura on an opponent's creature") {
                projected.hasKeyword(game.findPermanent("Unholy Strength")!!, Keyword.UMBRA_ARMOR) shouldBe false
            }
            withClue("the Mystic itself is not an Aura") {
                projected.hasKeyword(game.findPermanent("Umbra Mystic")!!, Keyword.UMBRA_ARMOR) shouldBe false
            }
        }

        test("follows a host whose control changed") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Umbra Mystic")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardAttachedTo(1, "Control Magic", "Hill Giant")
                .withCardAttachedTo(2, "Holy Strength", "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val projected = game.state.projectedState
            projected.getController(game.findPermanent("Hill Giant")!!) shouldBe game.player1Id
            withClue("Auras on the stolen Hill Giant are attached to a permanent P1 controls") {
                projected.hasKeyword(game.findPermanent("Holy Strength")!!, Keyword.UMBRA_ARMOR) shouldBe true
                projected.hasKeyword(game.findPermanent("Control Magic")!!, Keyword.UMBRA_ARMOR) shouldBe true
            }
        }

        test("the granted armor saves the enchanted creature and destroys the Aura instead") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Umbra Mystic")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Holy Strength", "Grizzly Bears")
                .withCardInHand(2, "Murder")
                .withLandsOnBattlefield(2, "Swamp", 3)
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(2, "Murder", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()

            withClue("Grizzly Bears survives") {
                game.findPermanent("Grizzly Bears") shouldNotBe null
            }
            game.isInGraveyard(1, "Holy Strength") shouldBe true
            game.isInGraveyard(1, "Grizzly Bears") shouldBe false
        }

        test("without the Mystic the Aura has no armor and the creature dies") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Holy Strength", "Grizzly Bears")
                .withCardInHand(2, "Murder")
                .withLandsOnBattlefield(2, "Swamp", 3)
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(2, "Murder", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }
    }
}
