package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.lea.cards.Terror
import com.wingedsheep.mtg.sets.definitions.lea.cards.Unsummon
import com.wingedsheep.mtg.sets.definitions.tsp.cards.GriffinGuide
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Griffin Guide (TSP #21): +2/+2 and flying, replaced by a 2/2 flying Griffin when the creature dies. */
class GriffinGuideScenarioTest : FunSpec({

    fun setup(): Pair<GameTestDriver, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(GriffinGuide, Terror, Unsummon))
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40))
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver to driver.activePlayer!!
    }

    fun GameTestDriver.cast(name: String, color: Color, mana: Int, target: EntityId) {
        val me = activePlayer!!
        val card = putCardInHand(me, name)
        giveMana(me, color, mana)
        castSpell(me, card, listOf(target)).error shouldBe null
        repeat(3) { if (state.stack.isNotEmpty()) bothPass() }
    }

    fun GameTestDriver.shouldBeGriffin(id: EntityId) {
        state.getEntity(id)!!.get<TokenComponent>() shouldNotBe null
        state.projectedState.getPower(id) shouldBe 2
        state.projectedState.getToughness(id) shouldBe 2
        state.projectedState.hasKeyword(id, Keyword.FLYING) shouldBe true
        state.projectedState.hasSubtype(id, "Griffin") shouldBe true
    }

    test("pumps the creature, leaves a Griffin when it dies, and again when that token dies") {
        val (driver, me) = setup()
        val courser = driver.putCreatureOnBattlefield(me, "Centaur Courser")
        driver.cast("Griffin Guide", Color.WHITE, 3, courser)
        driver.state.projectedState.getPower(courser) shouldBe 5
        driver.state.projectedState.getToughness(courser) shouldBe 5
        driver.state.projectedState.hasKeyword(courser, Keyword.FLYING) shouldBe true

        driver.cast("Terror", Color.BLACK, 2, courser)
        val griffin = driver.getCreatures(me).single()
        driver.shouldBeGriffin(griffin)

        driver.cast("Griffin Guide", Color.WHITE, 3, griffin)
        driver.state.projectedState.getPower(griffin) shouldBe 4
        driver.cast("Terror", Color.BLACK, 2, griffin)
        val second = driver.getCreatures(me).single()
        second shouldNotBe griffin
        driver.shouldBeGriffin(second)
    }

    test("makes no Griffin when the creature is returned to hand") {
        val (driver, me) = setup()
        val courser = driver.putCreatureOnBattlefield(me, "Centaur Courser")
        driver.cast("Griffin Guide", Color.WHITE, 3, courser)
        driver.cast("Unsummon", Color.BLUE, 1, courser)
        driver.getCreatures(me).shouldBeEmpty()
        driver.getGraveyardCardNames(me).contains("Griffin Guide") shouldBe true
    }
})
