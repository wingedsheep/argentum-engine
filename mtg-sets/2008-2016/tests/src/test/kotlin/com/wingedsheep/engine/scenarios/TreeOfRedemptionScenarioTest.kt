package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.isd.cards.TreeOfRedemption
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Scenario tests for Tree of Redemption (ISD #207) — {3}{G} Creature — Plant, 0/13.
 *
 * "Defender
 *  {T}: Exchange your life total with this creature's toughness."
 *
 * Pins the controller side of the toughness variant of `ExchangeLifeAndStatEffect`
 * (CR 701.12g) — Tree of Perdition covers the targeted-opponent side:
 *  1. at 20 life the controller loses down to 13 and the Tree becomes a 0/20;
 *  2. at low life the controller gains up to 13 and the Tree becomes a 0/3.
 */
class TreeOfRedemptionScenarioTest : ScenarioTestBase() {

    init {
        val exchangeAbilityId = TreeOfRedemption.activatedAbilities.first().id

        fun exchangeAt(life: Int, expectedLife: Int, expectedToughness: Int) {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Tree of Redemption")
                .withLifeTotal(1, life)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val tree = game.findPermanent("Tree of Redemption")!!

            val result = game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = tree,
                    abilityId = exchangeAbilityId
                )
            )
            withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
            game.resolveStack()

            withClue("controller's life becomes the Tree's former toughness") {
                game.getLifeTotal(1) shouldBe expectedLife
            }
            withClue("the Tree's toughness becomes the controller's former life total") {
                game.state.projectedState.getToughness(tree) shouldBe expectedToughness
            }
            withClue("the opponent is untouched") {
                game.getLifeTotal(2) shouldBe 20
            }
        }

        context("Tree of Redemption") {

            test("at 20 life the controller drops to 13 and the Tree becomes a 0/20") {
                exchangeAt(life = 20, expectedLife = 13, expectedToughness = 20)
            }

            test("at 3 life the controller goes up to 13 and the Tree becomes a 0/3") {
                exchangeAt(life = 3, expectedLife = 13, expectedToughness = 3)
            }
        }
    }
}
