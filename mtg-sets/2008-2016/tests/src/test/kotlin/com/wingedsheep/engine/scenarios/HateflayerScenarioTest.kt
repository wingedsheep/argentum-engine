package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.Hateflayer
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Hateflayer (EVE #55) — {5}{R}{R} Creature — Elemental 5/5.
 *
 *   Wither
 *   {2}{R}, {Q}: This creature deals damage equal to its power to any target.
 */
class HateflayerScenarioTest : ScenarioTestBase() {

    private val abilityId = Hateflayer.activatedAbilities.first().id

    init {
        test("once tapped by attacking, it untaps to deal 5 withering damage to a creature") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Hateflayer")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardOnBattlefield(2, "Colossus of Sardia")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val flayer = game.findPermanent("Hateflayer")!!
            val colossus = game.findPermanent("Colossus of Sardia")!!
            fun activate() = game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = flayer,
                    abilityId = abilityId,
                    targets = listOf(ChosenTarget.Permanent(colossus)),
                )
            )

            withClue("{Q} can't be paid while Hateflayer is untapped") {
                activate().error shouldNotBe null
            }

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hateflayer" to 2)).error shouldBe null
            game.state.getEntity(flayer)?.has<TappedComponent>() shouldBe true

            activate().error shouldBe null
            game.resolveStack()

            game.state.getEntity(flayer)?.has<TappedComponent>() shouldBe false
            withClue("wither turns the 5 damage into five -1/-1 counters on the 9/9") {
                game.state.getEntity(colossus)?.get<CountersComponent>()
                    ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 5
                game.state.projectedState.getToughness(colossus) shouldBe 4
            }
        }

        test("it can aim the damage at a player") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Hateflayer", tapped = true)
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = game.findPermanent("Hateflayer")!!,
                    abilityId = abilityId,
                    targets = listOf(ChosenTarget.Player(game.player2Id)),
                )
            ).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 15
        }
    }
}
