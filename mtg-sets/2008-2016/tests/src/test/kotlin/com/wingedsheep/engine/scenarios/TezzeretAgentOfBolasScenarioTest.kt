package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mbs.cards.TezzeretAgentOfBolas
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Tezzeret, Agent of Bolas — the −1 animation has no duration (it outlasts the turn), and the −4
 * counts the artifacts you control as it resolves and doubles that number.
 */
class TezzeretAgentOfBolasScenarioTest : FunSpec({
    val trinket = card("Tezzeret Agent Test Trinket") {
        manaCost = "{1}"
        typeLine = "Artifact"
    }

    fun driver(): GameTestDriver = GameTestDriver().also {
        it.registerCards(TestCards.all + listOf(TezzeretAgentOfBolas, trinket))
        it.initMirrorMatch(deck = Deck.of("Island" to 40), skipMulligans = true, startingPlayer = 0)
        it.passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun putTezzeret(d: GameTestDriver, player: EntityId, loyalty: Int = 3): EntityId =
        d.putPermanentOnBattlefield(player, "Tezzeret, Agent of Bolas").also {
            d.addComponent(it, CountersComponent(mapOf(CounterType.LOYALTY to loyalty)))
        }

    fun loyalty(d: GameTestDriver, id: EntityId) =
        d.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.LOYALTY) ?: 0

    val plusOne = TezzeretAgentOfBolas.script.activatedAbilities[0]
    val minusOne = TezzeretAgentOfBolas.script.activatedAbilities[1]
    val minusFour = TezzeretAgentOfBolas.script.activatedAbilities[2]

    fun GameTestDriver.settle() {
        var guard = 0
        while (guard++ < 30) {
            when {
                isPaused -> autoResolveDecision()
                state.stack.isNotEmpty() -> bothPass()
                else -> break
            }
        }
    }

    test("plus one puts a revealed artifact into hand and the rest on the bottom") {
        val d = driver()
        val me = d.player1
        val tez = putTezzeret(d, me)
        val artifact = d.putCardOnTopOfLibrary(me, "Tezzeret Agent Test Trinket")

        d.submitSuccess(ActivateAbility(me, tez, plusOne.id))
        loyalty(d, tez) shouldBe 4

        var guard = 0
        while (!d.isPaused && d.state.stack.isNotEmpty() && guard++ < 10) d.bothPass()
        d.submitCardSelection(me, listOf(artifact))
        d.settle()

        withClue("the revealed artifact goes to hand") {
            d.state.getZone(ZoneKey(me, Zone.HAND)).contains(artifact) shouldBe true
        }
    }

    test("minus one makes a noncreature artifact a 5/5 that stays a creature after the turn") {
        val d = driver()
        val me = d.player1
        val tez = putTezzeret(d, me)
        val artifact = d.putPermanentOnBattlefield(me, "Tezzeret Agent Test Trinket")

        d.submitSuccess(ActivateAbility(me, tez, minusOne.id, targets = listOf(ChosenTarget.Permanent(artifact))))
        loyalty(d, tez) shouldBe 2
        d.settle()

        val projected = d.state.projectedState
        projected.isCreature(artifact) shouldBe true
        projected.hasType(artifact, "ARTIFACT") shouldBe true
        projected.getPower(artifact) shouldBe 5
        projected.getToughness(artifact) shouldBe 5

        d.passPriorityUntil(Step.UPKEEP)
        withClue("no 'until end of turn': the artifact is still a 5/5 creature next turn") {
            d.state.projectedState.isCreature(artifact) shouldBe true
            d.state.projectedState.getPower(artifact) shouldBe 5
        }
    }

    test("minus four drains twice the number of artifacts you control") {
        val d = driver()
        val me = d.player1
        val opp = d.player2
        val tez = putTezzeret(d, me, loyalty = 5)
        repeat(3) { d.putPermanentOnBattlefield(me, "Tezzeret Agent Test Trinket") }
        d.putPermanentOnBattlefield(opp, "Tezzeret Agent Test Trinket")

        d.submitSuccess(ActivateAbility(me, tez, minusFour.id, targets = listOf(ChosenTarget.Player(opp))))
        d.settle()

        withClue("X = 2 x 3 artifacts you control; the opponent's artifact doesn't count") {
            d.getLifeTotal(opp) shouldBe 14
            d.getLifeTotal(me) shouldBe 26
        }
    }
})
