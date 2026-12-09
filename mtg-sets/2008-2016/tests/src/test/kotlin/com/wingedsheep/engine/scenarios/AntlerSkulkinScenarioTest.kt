package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.AntlerSkulkin
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Antler Skulkin (EVE #167) — {5} Artifact Creature — Scarecrow 3/3.
 *
 *   {2}: Target white creature gains persist until end of turn.
 *
 * Pins that the granted persist returns the white creature with a -1/-1 counter when it dies, and
 * that a non-white creature isn't a legal target.
 */
class AntlerSkulkinScenarioTest : ScenarioTestBase() {

    private val abilityId = AntlerSkulkin.activatedAbilities.first().id

    init {
        test("a white creature granted persist returns with a -1/-1 counter when destroyed") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Antler Skulkin")
                .withCardOnBattlefield(1, "Serra Angel")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withCardInHand(1, "Terror")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val angel = game.findPermanent("Serra Angel")!!
            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = game.findPermanent("Antler Skulkin")!!,
                    abilityId = abilityId,
                    targets = listOf(ChosenTarget.Permanent(angel)),
                )
            ).error shouldBe null
            game.resolveStack()

            game.castSpell(1, "Terror", angel).error shouldBe null
            game.resolveStack()

            val returned = game.findPermanent("Serra Angel")
            withClue("persist brought the Angel back") {
                returned shouldNotBe null
                game.isInGraveyard(1, "Serra Angel") shouldBe false
            }
            withClue("with a -1/-1 counter, as a 3/3") {
                game.state.getEntity(returned!!)?.get<CountersComponent>()
                    ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 1
                game.state.projectedState.getPower(returned) shouldBe 3
            }
        }

        test("a non-white creature can't be targeted") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Antler Skulkin")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = game.findPermanent("Antler Skulkin")!!,
                    abilityId = abilityId,
                    targets = listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!)),
                )
            ).error shouldNotBe null
        }
    }
}
