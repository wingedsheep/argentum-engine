package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Echo Mage (ROE #64) — Level up {1}{U}; printed 2/3.
 * LEVEL 2-3 — 2/4, "{U}{U}, {T}: Copy target instant or sorcery spell. You may choose new targets for the copy."
 * LEVEL 4+ — 2/5, "{U}{U}, {T}: Copy target instant or sorcery spell twice. You may choose new targets for the copies."
 *
 * Lightning Bolt is the probe: each copy pauses for a retarget prompt, so the prompt count reads
 * the copy count directly, and the opponent's life confirms every copy (and the original) resolved.
 */
class EchoMageScenarioTest : ScenarioTestBase() {
    init {
        val granted = cardRegistry.getCard("Echo Mage")!!.script.staticAbilities
            .filterIsInstance<ConditionalStaticAbility>()
            .map { it.ability }
            .filterIsInstance<GrantActivatedAbility>()
        val copyOnceId = granted[0].ability.id
        val copyTwiceId = granted[1].ability.id

        fun board() = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Echo Mage")
            .withCardInHand(1, "Lightning Bolt")
            .withLandsOnBattlefield(1, "Mountain", 1)
            .withLandsOnBattlefield(1, "Island", 2)
            .withActivePlayer(1)
            .withPriorityPlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun TestGame.addLevels(id: EntityId, n: Int) {
            state = state.updateEntity(id) { c ->
                val existing = c.get<CountersComponent>() ?: CountersComponent()
                c.with(existing.withAdded(CounterType.LEVEL, n))
            }
        }

        fun TestGame.pt(id: EntityId) = state.projectedState.let { it.getPower(id) to it.getToughness(id) }

        /** Cast Bolt at the opponent and return its stack id. */
        fun TestGame.boltOpponent(): EntityId {
            val cast = castSpellTargetingPlayer(1, "Lightning Bolt", 2)
            withClue("cast bolt: ${cast.error}") { cast.error shouldBe null }
            return state.stack.single { state.getEntity(it)?.get<CardComponent>()?.name == "Lightning Bolt" }
        }

        /** Empty the stack, aiming every copy at the opponent; returns the number of retarget prompts. */
        fun TestGame.drain(): Int {
            var prompts = 0
            var guard = 0
            while ((state.stack.isNotEmpty() || state.pendingDecision != null) && guard++ < 40) {
                val decision = state.pendingDecision
                if (decision != null) {
                    withClue("unexpected decision $decision") { (decision is ChooseTargetsDecision) shouldBe true }
                    prompts++
                    selectTargets(listOf(player2Id)).error shouldBe null
                } else {
                    passPriority().error shouldBe null
                }
            }
            return prompts
        }

        test("levels 0 and 1: printed 2/3 and no copy ability") {
            val game = board()
            val mage = game.findPermanent("Echo Mage").shouldNotBeNull()
            game.pt(mage) shouldBe (2 to 3)
            val bolt = game.boltOpponent()

            game.execute(ActivateAbility(game.player1Id, mage, copyOnceId, listOf(ChosenTarget.Spell(bolt))))
                .error.shouldNotBeNull()

            game.addLevels(mage, 1)
            game.pt(mage) shouldBe (2 to 3)
            game.execute(ActivateAbility(game.player1Id, mage, copyOnceId, listOf(ChosenTarget.Spell(bolt))))
                .error.shouldNotBeNull()
            game.execute(ActivateAbility(game.player1Id, mage, copyTwiceId, listOf(ChosenTarget.Spell(bolt))))
                .error.shouldNotBeNull()
        }

        test("level 2: 2/4, copies target instant once and both resolve") {
            val game = board()
            val mage = game.findPermanent("Echo Mage").shouldNotBeNull()
            game.addLevels(mage, 2)
            game.pt(mage) shouldBe (2 to 4)
            val bolt = game.boltOpponent()

            // The level 4+ ability isn't available yet.
            game.execute(ActivateAbility(game.player1Id, mage, copyTwiceId, listOf(ChosenTarget.Spell(bolt))))
                .error.shouldNotBeNull()

            val result = game.execute(ActivateAbility(game.player1Id, mage, copyOnceId, listOf(ChosenTarget.Spell(bolt))))
            withClue("activate: ${result.error}") { result.error shouldBe null }

            game.drain() shouldBe 1
            game.getLifeTotal(2) shouldBe 14
        }

        test("level 4: 2/5, copies target instant twice and all three resolve") {
            val game = board()
            val mage = game.findPermanent("Echo Mage").shouldNotBeNull()
            game.addLevels(mage, 4)
            game.pt(mage) shouldBe (2 to 5)
            val bolt = game.boltOpponent()

            // The level 2-3 ability is gone once the mage reaches level 4.
            game.execute(ActivateAbility(game.player1Id, mage, copyOnceId, listOf(ChosenTarget.Spell(bolt))))
                .error.shouldNotBeNull()

            val result = game.execute(ActivateAbility(game.player1Id, mage, copyTwiceId, listOf(ChosenTarget.Spell(bolt))))
            withClue("activate: ${result.error}") { result.error shouldBe null }

            game.drain() shouldBe 2
            game.getLifeTotal(2) shouldBe 11
        }
    }
}
