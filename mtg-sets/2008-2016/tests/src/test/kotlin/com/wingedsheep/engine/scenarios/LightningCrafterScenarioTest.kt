package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Lightning Crafter (MOR #93) — champion a Goblin *or* Shaman, plus "{T}: deal 3 damage to any
 * target". The champion keyword's matrix lives in `ChampionKeywordTest`; this pins the two-noun
 * quality and the tap ability.
 */
class LightningCrafterScenarioTest : ScenarioTestBase() {

    init {
        context("Lightning Crafter — champion a Goblin or Shaman") {

            test("Goblins and Shamans you control are offered, other creatures are not") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardInHand(1, "Lightning Crafter")
                    .withCardOnBattlefield(1, "Raging Goblin")
                    .withCardOnBattlefield(1, "Flamekin Harbinger")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withLandsOnBattlefield(1, "Mountain", 4)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Lightning Crafter").error shouldBe null
                game.resolveStack()

                val decision = game.getPendingDecision() as SelectCardsDecision
                withClue("a Goblin Berserker is a Goblin") {
                    decision.options shouldContain game.findPermanent("Raging Goblin")!!
                }
                withClue("an Elemental Shaman is a Shaman") {
                    decision.options shouldContain game.findPermanent("Flamekin Harbinger")!!
                }
                withClue("a Bear is neither") {
                    decision.options shouldNotContain game.findPermanent("Grizzly Bears")!!
                }
                withClue("champion exiles *another* permanent") {
                    decision.options shouldNotContain game.findPermanent("Lightning Crafter")!!
                }
            }

            test("with no other Goblin or Shaman it is sacrificed") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardInHand(1, "Lightning Crafter")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withLandsOnBattlefield(1, "Mountain", 4)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Lightning Crafter").error shouldBe null
                game.resolveStack()

                game.isInGraveyard(1, "Lightning Crafter") shouldBe true
                game.isOnBattlefield("Grizzly Bears") shouldBe true
            }

            test("championing a Shaman keeps the Crafter, and it returns when the Crafter dies") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardInHand(1, "Lightning Crafter")
                    .withCardInHand(1, "Doom Blade")
                    .withCardOnBattlefield(1, "Flamekin Harbinger")
                    .withLandsOnBattlefield(1, "Mountain", 4)
                    .withLandsOnBattlefield(1, "Swamp", 2)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val harbinger = game.findPermanent("Flamekin Harbinger")!!
                game.castSpell(1, "Lightning Crafter").error shouldBe null
                game.resolveStack()
                game.selectCards(listOf(harbinger)).error shouldBe null
                game.resolveStack()
                game.isInExile(1, "Flamekin Harbinger") shouldBe true
                game.isOnBattlefield("Lightning Crafter") shouldBe true

                game.castSpell(1, "Doom Blade", game.findPermanent("Lightning Crafter")!!)
                    .error shouldBe null
                game.resolveStack()
                game.isOnBattlefield("Flamekin Harbinger") shouldBe true
            }
        }

        context("Lightning Crafter — {T}: 3 damage to any target") {

            test("deals 3 damage to a player") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, "Lightning Crafter")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val crafter = game.findPermanent("Lightning Crafter")!!
                val ability = cardRegistry.getCard("Lightning Crafter")!!.script.activatedAbilities.single()
                game.execute(
                    ActivateAbility(
                        game.player1Id, crafter, ability.id,
                        targets = listOf(ChosenTarget.Player(game.player2Id))
                    )
                ).error shouldBe null
                game.resolveStack()

                game.getLifeTotal(2) shouldBe 17
            }

            test("deals 3 damage to a creature") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, "Lightning Crafter")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val crafter = game.findPermanent("Lightning Crafter")!!
                val bears = game.findPermanent("Grizzly Bears")!!
                val ability = cardRegistry.getCard("Lightning Crafter")!!.script.activatedAbilities.single()
                game.execute(
                    ActivateAbility(
                        game.player1Id, crafter, ability.id,
                        targets = listOf(ChosenTarget.Permanent(bears))
                    )
                ).error shouldBe null
                game.resolveStack()

                game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            }
        }
    }
}
