package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.handlers.continuations.entityIdToChosenTarget
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Heart of Light (BOK #6) — {2}{W} Enchantment — Aura.
 *
 * "Enchant creature. Prevent all damage that would be dealt to and dealt by enchanted creature."
 *
 * Unlike Gaseous Form, the prevention isn't limited to combat damage: a spell aimed at the creature,
 * the creature's own activated ping, and its combat damage are all prevented.
 */
class HeartOfLightScenarioTest : ScenarioTestBase() {

    init {
        context("Heart of Light") {

            test("damage a spell would deal to the enchanted creature is prevented") {
                val game = scenario()
                    .withPlayers("Light Player", "Opponent")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardAttachedTo(1, "Heart of Light", "Grizzly Bears")
                    .withCardInHand(1, "Shock")
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val bears = game.findPermanent("Grizzly Bears")!!
                game.castSpell(1, "Shock", bears).error shouldBe null
                game.resolveStack()

                withClue("Shock's 2 damage to the enchanted 2/2 was prevented") {
                    game.isOnBattlefield("Grizzly Bears") shouldBe true
                    (game.state.getEntity(bears)?.get<DamageComponent>()?.amount ?: 0) shouldBe 0
                }
            }

            test("non-combat damage the enchanted creature deals is prevented") {
                val game = scenario()
                    .withPlayers("Light Player", "Opponent")
                    .withCardOnBattlefield(1, "Prodigal Sorcerer")
                    .withCardAttachedTo(1, "Heart of Light", "Prodigal Sorcerer")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val sorcerer = game.findPermanent("Prodigal Sorcerer")!!
                val abilityId = cardRegistry.getCard("Prodigal Sorcerer")!!.script.activatedAbilities[0].id
                game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = sorcerer,
                        abilityId = abilityId,
                        targets = listOf(entityIdToChosenTarget(game.state, game.player2Id))
                    )
                ).error shouldBe null
                game.resolveStack()

                withClue("the enchanted Prodigal Sorcerer's ping to the opponent was prevented") {
                    game.getLifeTotal(2) shouldBe 20
                }
            }

            test("combat damage dealt by and to the enchanted creature is prevented") {
                val game = scenario()
                    .withPlayers("Light Player", "Opponent")
                    .withCardOnBattlefield(1, "Hill Giant")
                    .withCardAttachedTo(1, "Heart of Light", "Hill Giant")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
                game.advanceToPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareBlockers(mapOf("Grizzly Bears" to listOf("Hill Giant"))).outcome shouldBe Outcome.Done
                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

                withClue("the enchanted 3/3 Hill Giant's combat damage to the blocking 2/2 was prevented") {
                    game.isOnBattlefield("Grizzly Bears") shouldBe true
                }
                val giant = game.findPermanent("Hill Giant")!!
                withClue("the blocker's combat damage to the enchanted Hill Giant was prevented") {
                    (game.state.getEntity(giant)?.get<DamageComponent>()?.amount ?: 0) shouldBe 0
                }
            }

            test("unblocked combat damage to a player is prevented") {
                val game = scenario()
                    .withPlayers("Light Player", "Opponent")
                    .withCardOnBattlefield(1, "Hill Giant")
                    .withCardAttachedTo(1, "Heart of Light", "Hill Giant")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

                withClue("the enchanted Hill Giant's 3 combat damage to the opponent was prevented") {
                    game.getLifeTotal(2) shouldBe 20
                }
            }
        }
    }
}
