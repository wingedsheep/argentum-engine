package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.handlers.continuations.entityIdToChosenTarget
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Vines of Vastwood — {G} Instant, Kicker {G} (ZEN #193).
 *
 * "Target creature can't be the target of spells or abilities your opponents control this turn.
 * If this spell was kicked, that creature gets +4/+4 until end of turn."
 *
 * Not hexproof (the card's ruling): "your opponents" are the caster's, so cast on an opponent's
 * creature it stops that opponent targeting their own creature, while the caster still may.
 */
class VinesOfVastwoodScenarioTest : ScenarioTestBase() {

    private fun TestGame.castVines(target: String, kicked: Boolean = false) {
        val vines = findCardsInHand(1, "Vines of Vastwood").single()
        val creature = findPermanent(target)!!
        execute(
            CastSpell(
                player1Id, vines, listOf(ChosenTarget.Permanent(creature)),
                declaredCostSlot = if (kicked) ChoiceSlot.KICKED else null
            )
        ).error shouldBe null
        resolveStack()
    }

    init {
        test("opponents' spells can't target the creature; unkicked it gets no bonus") {
            val game = scenario()
                .withPlayers("Caster", "Opponent")
                .withCardInHand(1, "Vines of Vastwood")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInHand(2, "Shock")
                .withLandsOnBattlefield(2, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castVines("Grizzly Bears")
            game.passPriority()
            val bears = game.findPermanent("Grizzly Bears")!!

            game.state.projectedState.getPower(bears) shouldBe 2
            game.castSpell(2, "Shock", bears).error shouldNotBe null
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }

        test("kicked, the creature also gets +4/+4 until end of turn") {
            val game = scenario()
                .withPlayers("Caster", "Opponent")
                .withCardInHand(1, "Vines of Vastwood")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castVines("Grizzly Bears", kicked = true)
            val bears = game.findPermanent("Grizzly Bears")!!

            game.state.projectedState.getPower(bears) shouldBe 6
            game.state.projectedState.getToughness(bears) shouldBe 6
        }

        test("opponents' abilities can't target it either") {
            val game = scenario()
                .withPlayers("Caster", "Opponent")
                .withCardInHand(1, "Vines of Vastwood")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardOnBattlefield(2, "Prodigal Sorcerer")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castVines("Grizzly Bears")
            game.passPriority()
            val bears = game.findPermanent("Grizzly Bears")!!
            val sorcerer = game.findPermanent("Prodigal Sorcerer")!!
            val abilityId = cardRegistry.getCard("Prodigal Sorcerer")!!.script.activatedAbilities[0].id

            game.execute(
                ActivateAbility(
                    playerId = game.player2Id,
                    sourceId = sorcerer,
                    abilityId = abilityId,
                    targets = listOf(entityIdToChosenTarget(game.state, bears))
                )
            ).error shouldNotBe null
        }

        test("cast on an opponent's creature, that opponent can't target their own creature — the caster can") {
            val game = scenario()
                .withPlayers("Caster", "Opponent")
                .withCardInHand(1, "Vines of Vastwood")
                .withCardInHand(1, "Shock")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(2, "Giant Growth")
                .withLandsOnBattlefield(2, "Forest", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castVines("Grizzly Bears")
            val bears = game.findPermanent("Grizzly Bears")!!

            withClue("the caster's own spell may still target it") {
                game.castSpell(1, "Shock", bears).error shouldBe null
            }
            game.passPriority()
            withClue("the creature's controller is the caster's opponent, so the lock binds them") {
                game.castSpell(2, "Giant Growth", bears).error shouldNotBe null
            }
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe false
        }

        test("a creature that leaves and returns is a new object the lock no longer names") {
            val game = scenario()
                .withPlayers("Caster", "Opponent")
                .withCardInHand(1, "Vines of Vastwood")
                .withCardInHand(1, "Unsummon")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardInHand(2, "Shock")
                .withLandsOnBattlefield(2, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castVines("Grizzly Bears")
            game.castSpell(1, "Unsummon", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.passPriority()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(2, "Shock", bears).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe false
        }
    }
}
