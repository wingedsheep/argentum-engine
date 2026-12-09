package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.DeityOfScars
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Deity of Scars (EVE #118) — {B/G}x5 Creature — Spirit Avatar 7/7.
 *
 *   Trample
 *   This creature enters with two -1/-1 counters on it.
 *   {B/G}, Remove a -1/-1 counter from this creature: Regenerate this creature.
 */
class DeityOfScarsScenarioTest : ScenarioTestBase() {

    private val regenAbilityId = DeityOfScars.activatedAbilities.first().id

    init {
        test("enters as a 5/5, and each regeneration spends a -1/-1 counter until none are left") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Deity of Scars")
                .withCardInHand(1, "Murder")
                .withLandsOnBattlefield(1, "Swamp", 10)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Deity of Scars").error shouldBe null
            game.resolveStack()

            val deity = game.findPermanent("Deity of Scars")!!
            fun counters() = game.state.getEntity(deity)?.get<CountersComponent>()
                ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) ?: 0
            fun regenerate() = game.execute(ActivateAbility(game.player1Id, deity, regenAbilityId))

            withClue("enters with two -1/-1 counters: a 5/5 trampler") {
                counters() shouldBe 2
                game.state.projectedState.getPower(deity) shouldBe 5
                game.state.projectedState.getToughness(deity) shouldBe 5
                game.state.projectedState.hasKeyword(deity, Keyword.TRAMPLE) shouldBe true
            }

            regenerate().error shouldBe null
            game.resolveStack()
            counters() shouldBe 1
            game.state.projectedState.getPower(deity) shouldBe 6

            game.castSpell(1, "Murder", deity).error shouldBe null
            game.resolveStack()
            withClue("the regeneration shield saved it from Murder") {
                game.isOnBattlefield("Deity of Scars") shouldBe true
            }

            regenerate().error shouldBe null
            game.resolveStack()
            counters() shouldBe 0
            game.state.projectedState.getPower(deity) shouldBe 7

            withClue("no -1/-1 counter left to remove, so the ability can't be activated") {
                regenerate().error shouldNotBe null
            }
        }
    }
}
