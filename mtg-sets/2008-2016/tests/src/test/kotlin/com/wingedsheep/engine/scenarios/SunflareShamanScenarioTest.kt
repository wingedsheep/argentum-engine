package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Sunflare Shaman (MOR #108) — "{1}{R}, {T}: X damage to any target and X damage to itself, where X
 * is the number of Elemental cards in your graveyard." Pins what X counts (Elemental creature cards,
 * Kindred Elemental spells, changelings; not other cards, not the opponent's graveyard), the zero
 * case, and the ruling that a Shaman killed in response counts itself and still deals the damage.
 */
class SunflareShamanScenarioTest : ScenarioTestBase() {

    private fun TestGame.activateAtBob() {
        val shaman = findPermanent("Sunflare Shaman")!!
        val ability = cardRegistry.getCard("Sunflare Shaman")!!.script.activatedAbilities.single()
        execute(
            ActivateAbility(player1Id, shaman, ability.id, targets = listOf(ChosenTarget.Player(player2Id)))
        ).error shouldBe null
    }

    init {
        context("Sunflare Shaman — X Elemental cards in your graveyard") {

            test("counts Elementals, Kindred Elementals and changelings in your graveyard only") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, "Sunflare Shaman")
                    .withLandsOnBattlefield(1, "Mountain", 2)
                    .withCardInGraveyard(1, "Flamekin Harbinger")
                    .withCardInGraveyard(1, "Consuming Bonfire")
                    .withCardInGraveyard(1, "Changeling Sentinel")
                    .withCardInGraveyard(1, "Grizzly Bears")
                    .withCardInGraveyard(2, "Flamekin Harbinger")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.activateAtBob()
                game.resolveStack()

                withClue("Harbinger + Kindred Bonfire + changeling = 3; Bears and Bob's Elemental don't count") {
                    game.getLifeTotal(2) shouldBe 17
                }
                withClue("it deals the same 3 damage to itself") {
                    game.isInGraveyard(1, "Sunflare Shaman") shouldBe true
                }
            }

            test("with no Elemental cards in your graveyard it deals no damage at all") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, "Sunflare Shaman")
                    .withLandsOnBattlefield(1, "Mountain", 2)
                    .withCardInGraveyard(1, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.activateAtBob()
                game.resolveStack()

                game.getLifeTotal(2) shouldBe 20
                game.isOnBattlefield("Sunflare Shaman") shouldBe true
            }

            test("killed in response, it counts itself and still deals the damage") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, "Sunflare Shaman")
                    .withCardInHand(1, "Lightning Bolt")
                    .withLandsOnBattlefield(1, "Mountain", 3)
                    .withCardInGraveyard(1, "Flamekin Harbinger")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.activateAtBob()
                game.castSpell(1, "Lightning Bolt", game.findPermanent("Sunflare Shaman")!!).error shouldBe null
                game.resolveStack()

                withClue("Harbinger + the Shaman itself = 2") {
                    game.getLifeTotal(2) shouldBe 18
                }
            }
        }
    }
}
