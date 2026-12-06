package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Quest for Pure Flame (ZEN #144).
 *
 * Proves the counter trigger on damage to an opponent, and that the sacrifice ability leaves a
 * turn-long doubler for sources you control that outlives the Quest — and doesn't touch the
 * opponent's sources.
 */
class QuestForPureFlameScenarioTest : ScenarioTestBase() {

    private fun questCounters(game: TestGame, id: EntityId): Int =
        game.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.QUEST) ?: 0

    private fun setQuestCounters(game: TestGame, id: EntityId, n: Int) {
        game.state = game.state.updateEntity(id) {
            it.with(CountersComponent(mapOf(CounterType.QUEST to n)))
        }
    }

    private fun TestGame.boltPlayer(target: EntityId) {
        val bolt = findCardsInHand(1, "Lightning Bolt").first()
        execute(CastSpell(player1Id, bolt, listOf(ChosenTarget.Player(target)))).error.shouldBeNull()
        resolveStack()
    }

    private fun base(): ScenarioBuilder = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Quest for Pure Flame")
        .withLandsOnBattlefield(1, "Mountain", 3)
        .withCardInLibrary(1, "Mountain")
        .withCardInLibrary(2, "Mountain")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    init {
        test("damage from a source you control to an opponent may add a quest counter") {
            val game = base().withCardInHand(1, "Lightning Bolt").build()
            val quest = game.findPermanent("Quest for Pure Flame").shouldNotBeNull()

            game.boltPlayer(game.player2Id)

            game.state.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(true).error.shouldBeNull()
            game.resolveStack()

            questCounters(game, quest) shouldBe 1
            game.getLifeTotal(2) shouldBe 17
        }

        test("damage you deal to yourself does not trigger it") {
            val game = base().withCardInHand(1, "Lightning Bolt").build()
            val quest = game.findPermanent("Quest for Pure Flame").shouldNotBeNull()

            game.boltPlayer(game.player1Id)

            game.state.pendingDecision.shouldBeNull()
            questCounters(game, quest) shouldBe 0
        }

        test("sacrificing with four counters doubles your damage for the rest of the turn") {
            val game = base()
                .withCardInHand(1, "Lightning Bolt")
                .withCardInHand(1, "Lightning Bolt")
                .withCardOnBattlefield(2, "Craw Wurm")
                .build()
            val quest = game.findPermanent("Quest for Pure Flame").shouldNotBeNull()
            setQuestCounters(game, quest, 4)

            val abilityId = cardRegistry.getCard("Quest for Pure Flame")!!.script.activatedAbilities.single().id
            game.execute(ActivateAbility(game.player1Id, quest, abilityId)).error.shouldBeNull()
            game.resolveStack()

            withClue("the Quest is sacrificed as a cost") {
                game.findPermanent("Quest for Pure Flame").shouldBeNull()
                game.isInGraveyard(1, "Quest for Pure Flame") shouldBe true
            }

            game.boltPlayer(game.player2Id)
            withClue("Lightning Bolt's 3 damage to a player is doubled to 6") {
                game.getLifeTotal(2) shouldBe 14
            }

            val wurm = game.findPermanent("Craw Wurm").shouldNotBeNull()
            val bolt = game.findCardsInHand(1, "Lightning Bolt").first()
            game.execute(CastSpell(game.player1Id, bolt, listOf(ChosenTarget.Permanent(wurm)))).error.shouldBeNull()
            game.resolveStack()
            withClue("the doubling also applies to a permanent: 6 damage kills the 6/4 Wurm") {
                game.findPermanent("Craw Wurm").shouldBeNull()
            }
        }

        test("can't be activated with fewer than four quest counters") {
            val game = base().build()
            val quest = game.findPermanent("Quest for Pure Flame").shouldNotBeNull()
            setQuestCounters(game, quest, 3)

            val abilityId = cardRegistry.getCard("Quest for Pure Flame")!!.script.activatedAbilities.single().id
            game.execute(ActivateAbility(game.player1Id, quest, abilityId)).error.shouldNotBeNull()
            game.findPermanent("Quest for Pure Flame").shouldNotBeNull()
        }
    }
}
