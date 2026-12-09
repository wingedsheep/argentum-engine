package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.AerieOuphes
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Aerie Ouphes (EVE #65) — {4}{G} Creature — Ouphe 3/3.
 *
 *   Sacrifice this creature: It deals damage equal to its power to target creature with flying.
 *   Persist
 *
 * Pins the last-known-power damage, the persist return (as a 2/2 with a -1/-1 counter), the
 * second sacrifice dealing only 2 and staying dead, and that a non-flier isn't a legal target.
 */
class AerieOuphesScenarioTest : ScenarioTestBase() {

    private val sacAbilityId = AerieOuphes.activatedAbilities.first().id

    init {
        test("sacrifice deals its last-known power, persists back, and the second sacrifice deals 2") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Aerie Ouphes")
                .withCardOnBattlefield(2, "Serra Angel") // 4/4 flier
                .withCardOnBattlefield(2, "Wind Drake") // 2/2 flier
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val angel = game.findPermanent("Serra Angel")!!
            val drake = game.findPermanent("Wind Drake")!!

            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = game.findPermanent("Aerie Ouphes")!!,
                    abilityId = sacAbilityId,
                    targets = listOf(ChosenTarget.Permanent(angel)),
                )
            ).error shouldBe null
            game.resolveStack()

            withClue("the sacrificed 3/3 deals 3, even though persist returned it before the ability resolved") {
                game.state.getEntity(angel)?.get<DamageComponent>()?.amount shouldBe 3
            }
            val returned = game.findPermanent("Aerie Ouphes")
            withClue("persist returns the Ouphes with a -1/-1 counter") {
                returned shouldNotBe null
                game.state.getEntity(returned!!)?.get<CountersComponent>()
                    ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 1
                game.state.projectedState.getPower(returned) shouldBe 2
            }

            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = returned!!,
                    abilityId = sacAbilityId,
                    targets = listOf(ChosenTarget.Permanent(drake)),
                )
            ).error shouldBe null
            game.resolveStack()

            withClue("the persisted 2/2 deals 2, killing the 2/2 drake") {
                game.isInGraveyard(2, "Wind Drake") shouldBe true
            }
            withClue("it already had a -1/-1 counter, so it stays in the graveyard") {
                game.isOnBattlefield("Aerie Ouphes") shouldBe false
                game.isInGraveyard(1, "Aerie Ouphes") shouldBe true
            }
        }

        test("a creature without flying is not a legal target") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Aerie Ouphes")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = game.findPermanent("Aerie Ouphes")!!,
                    abilityId = sacAbilityId,
                    targets = listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!)),
                )
            ).error shouldNotBe null
            game.isOnBattlefield("Aerie Ouphes") shouldBe true
        }
    }
}
