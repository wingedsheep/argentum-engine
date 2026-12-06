package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.wwk.cards.CanopyCover
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain

class CanopyCoverScenarioTest : FunSpec({
    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(CanopyCover))
        initMirrorMatch(Deck.of("Forest" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.enchant(creature: EntityId) {
        val aura = putCardInHand(player1, "Canopy Cover")
        giveMana(player1, Color.GREEN, 2)
        castSpell(player1, aura, listOf(creature)).error shouldBe null
        bothPass().error shouldBe null
        stackSize shouldBe 0
    }

    fun GameTestDriver.bolt(caster: EntityId, target: EntityId) = run {
        val bolt = putCardInHand(caster, "Lightning Bolt")
        // Passing priority can end the step and empty mana pools, so the mana comes after.
        if (priorityPlayer != caster) passPriority(priorityPlayer!!).error shouldBe null
        giveMana(caster, Color.RED, 1)
        castSpell(caster, bolt, listOf(target))
    }

    test("an opponent can't target the enchanted creature, but its controller can") {
        val d = driver()
        val creature = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        d.enchant(creature)
        d.state.projectedState.hasKeyword(creature, Keyword.HEXPROOF) shouldBe false
        d.bolt(d.player2, creature).error shouldContain "can't be the target"
        d.bolt(d.player1, creature).error shouldBe null
    }

    test("not hexproof: an Aura on an opponent's creature stops that opponent targeting it") {
        val d = driver()
        val creature = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.enchant(creature)
        d.bolt(d.player2, creature).error shouldContain "can't be the target"
        d.bolt(d.player1, creature).error shouldBe null
    }

    test("the enchanted creature can be blocked only by creatures with flying or reach") {
        val d = driver()
        val attacker = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        d.enchant(attacker)
        val bears = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val angel = d.putCreatureOnBattlefield(d.player2, "Serra Angel")
        val spider = d.putCreatureOnBattlefield(d.player2, "Giant Spider")
        d.removeSummoningSickness(attacker)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, listOf(attacker), defendingPlayer = d.player2).error shouldBe null
        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        d.declareBlockers(d.player2, mapOf(bears to listOf(attacker))).error shouldNotBe null
        d.declareBlockers(d.player2, mapOf(angel to listOf(attacker), spider to listOf(attacker))).error shouldBe null
    }
})
