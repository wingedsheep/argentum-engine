package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.handlers.continuations.entityIdToChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Skulking Knight — Flanking; sacrificed when it becomes the target of a spell or ability. */
class SkulkingKnightScenarioTest : ScenarioTestBase() {
    init {
        fun board() = scenario()
            .withPlayers("First", "Second")
            .withCardOnBattlefield(1, "Skulking Knight")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

        test("its controller's own spell targeting it makes them sacrifice it") {
            val game = board()
                .withCardInHand(1, "Giant Growth")
                .withLandsOnBattlefield(1, "Forest", 1)
                .build()
            val knight = game.findPermanent("Skulking Knight")!!

            game.castSpell(1, "Giant Growth", knight).error shouldBe null
            game.resolveStack()

            game.findPermanent("Skulking Knight") shouldBe null
            game.isInGraveyard(1, "Skulking Knight") shouldBe true
            game.isInGraveyard(1, "Giant Growth") shouldBe true
        }

        test("an opponent's ability targeting it makes its controller sacrifice it") {
            val game = board()
                .withCardOnBattlefield(2, "Prodigal Sorcerer")
                .withActivePlayer(2)
                .build()
            val knight = game.findPermanent("Skulking Knight")!!
            val ping = cardRegistry.getCard("Prodigal Sorcerer")!!.activatedAbilities[0].id

            game.execute(
                ActivateAbility(
                    playerId = game.player2Id,
                    sourceId = game.findPermanent("Prodigal Sorcerer")!!,
                    abilityId = ping,
                    targets = listOf(entityIdToChosenTarget(game.state, knight)),
                )
            ).error shouldBe null
            game.resolveStack()

            // 1 damage alone would not kill a 3/3.
            game.findPermanent("Skulking Knight") shouldBe null
            game.isInGraveyard(1, "Skulking Knight") shouldBe true
        }

        test("flanking shrinks the blocker without targeting, so the Knight is not sacrificed") {
            val game = board()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Skulking Knight" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Skulking Knight"))).error shouldBe null
            game.resolveStack()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(bears) shouldBe 1
            game.state.projectedState.getToughness(bears) shouldBe 1
            game.isOnBattlefield("Skulking Knight") shouldBe true
        }
    }
}
