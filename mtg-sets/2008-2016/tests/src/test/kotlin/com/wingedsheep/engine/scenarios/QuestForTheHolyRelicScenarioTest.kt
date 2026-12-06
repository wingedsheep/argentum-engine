package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Quest for the Holy Relic (ZEN #33).
 *
 * Proves the cast trigger adds a quest counter, and that the sacrifice ability searches out an
 * Equipment, puts it onto the battlefield and attaches it to a creature you choose at resolution —
 * not targeted, so a shroud creature is a legal host — or leaves it unattached when you control no
 * creature.
 */
class QuestForTheHolyRelicScenarioTest : ScenarioTestBase() {

    private fun questCounters(game: TestGame, id: EntityId): Int =
        game.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.QUEST) ?: 0

    private fun setQuestCounters(game: TestGame, id: EntityId, n: Int) {
        game.state = game.state.updateEntity(id) {
            it.with(CountersComponent(mapOf(CounterType.QUEST to n)))
        }
    }

    private fun TestGame.hostOf(id: EntityId): EntityId? =
        state.getEntity(id)?.get<AttachedToComponent>()?.targetId

    private fun TestGame.activateQuest(quest: EntityId) {
        val abilityId = cardRegistry.getCard("Quest for the Holy Relic")!!.script.activatedAbilities.single().id
        execute(ActivateAbility(player1Id, quest, abilityId)).error.shouldBeNull()
        resolveStack()
    }

    private fun base(): ScenarioBuilder = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Quest for the Holy Relic")
        .withLandsOnBattlefield(1, "Forest", 2)
        .withCardInLibrary(1, "Bonesplitter")
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(2, "Forest")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    init {
        test("casting a creature spell may add a quest counter") {
            val game = base().withCardInHand(1, "Grizzly Bears").build()
            val quest = game.findPermanent("Quest for the Holy Relic").shouldNotBeNull()

            game.castSpell(1, "Grizzly Bears").error.shouldBeNull()
            game.resolveStack() // the trigger asks "you may" as it resolves, above the Bears
            game.state.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(true).error.shouldBeNull()
            game.resolveStack()

            questCounters(game, quest) shouldBe 1
            game.findPermanent("Grizzly Bears").shouldNotBeNull()
        }

        test("sacrificing with five counters fetches an Equipment and attaches it to a chosen creature, shroud included") {
            val game = base()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Elvish Lookout")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            val quest = game.findPermanent("Quest for the Holy Relic").shouldNotBeNull()
            setQuestCounters(game, quest, 5)
            val bonesplitter = game.findCardsInLibrary(1, "Bonesplitter").single()
            val lookout = game.findPermanent("Elvish Lookout").shouldNotBeNull()
            val myBears = game.state.getBattlefield().single { id ->
                game.state.getEntity(id)?.get<CardComponent>()?.name ==
                    "Grizzly Bears" && game.state.projectedState.getController(id) == game.player1Id
            }

            game.activateQuest(quest)
            game.isInGraveyard(1, "Quest for the Holy Relic") shouldBe true

            val search = game.state.pendingDecision
            search.shouldBeInstanceOf<SelectCardsDecision>()
            search.options shouldContainExactlyInAnyOrder listOf(bonesplitter)
            game.selectCards(listOf(bonesplitter)).error.shouldBeNull()

            val host = game.state.pendingDecision
            host.shouldBeInstanceOf<ChooseTargetsDecision>()
            host.legalTargets[0]!! shouldContainExactlyInAnyOrder listOf(myBears, lookout)
            game.selectTargets(listOf(lookout)).error.shouldBeNull()

            game.state.pendingDecision.shouldBeNull()
            game.findPermanent("Bonesplitter") shouldBe bonesplitter
            game.hostOf(bonesplitter) shouldBe lookout
            game.state.projectedState.getPower(lookout) shouldBe 3
        }

        test("with no creature to equip, the Equipment enters unattached") {
            val game = base().build()
            val quest = game.findPermanent("Quest for the Holy Relic").shouldNotBeNull()
            setQuestCounters(game, quest, 5)
            val bonesplitter = game.findCardsInLibrary(1, "Bonesplitter").single()

            game.activateQuest(quest)
            game.selectCards(listOf(bonesplitter)).error.shouldBeNull()

            game.state.pendingDecision.shouldBeNull()
            game.findPermanent("Bonesplitter") shouldBe bonesplitter
            game.hostOf(bonesplitter).shouldBeNull()
        }

        test("can't be activated with fewer than five quest counters") {
            val game = base().build()
            val quest = game.findPermanent("Quest for the Holy Relic").shouldNotBeNull()
            setQuestCounters(game, quest, 4)

            val abilityId = cardRegistry.getCard("Quest for the Holy Relic")!!.script.activatedAbilities.single().id
            game.execute(ActivateAbility(game.player1Id, quest, abilityId)).error.shouldNotBeNull()
            game.findPermanent("Quest for the Holy Relic").shouldNotBeNull()
        }
    }
}
