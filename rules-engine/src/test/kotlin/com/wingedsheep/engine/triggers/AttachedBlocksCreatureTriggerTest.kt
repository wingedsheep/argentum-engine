package com.wingedsheep.engine.triggers

import com.wingedsheep.engine.event.PendingTrigger
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

/**
 * `Triggers.attached.blocks(attackerFilter)` — "whenever equipped creature blocks a [filter]
 * creature" (Shield of the Righteous). The equipped/enchanted creature is the blocker; the
 * trigger fires once per blocked attacker matching the filter, with that attacker as the
 * triggering entity and the attachment as the source. It must fire exactly once (the attachment
 * path stays out of it) and never for the attachment's host being blocked or another blocker.
 */
class AttachedBlocksCreatureTriggerTest : FunSpec({
    val flyerShield = card("Flyer Shield") {
        typeLine = "Artifact — Equipment"
        triggeredAbility {
            trigger = Triggers.attached.blocks(attackerFilter = GameObjectFilter.Creature.withKeyword(Keyword.FLYING))
            effect = Effects.GainLife(1)
        }
    }
    val plainShield = card("Plain Shield") {
        typeLine = "Artifact — Equipment"
        triggeredAbility { trigger = Triggers.attached.blocks(); effect = Effects.GainLife(1) }
    }
    val reachWall = card("Reach Wall") {
        typeLine = "Creature"; power = 0; toughness = 4
        keywords(Keyword.REACH)
    }
    val bird = card("Test Bird") {
        typeLine = "Creature"; power = 1; toughness = 1
        keywords(Keyword.FLYING)
    }
    val bear = card("Test Bear") { typeLine = "Creature"; power = 2; toughness = 2 }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(flyerShield, plainShield, reachWall, bird, bear))
        initMirrorMatch(Deck.of("Plains" to 40)); passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.attacker(name: String): EntityId {
        val opp = getOpponent(activePlayer!!)
        return putCreatureOnBattlefield(activePlayer!!, name).also { addComponent(it, AttackingComponent(opp)) }
    }

    /** The defender equips [shield] to a fresh Reach Wall (unless [equip] is false) and blocks [attacker] with it. */
    fun GameTestDriver.blockWithShielded(
        attacker: EntityId, shield: String, equip: Boolean = true,
    ): Triple<EntityId, EntityId, List<PendingTrigger>> {
        val opp = getOpponent(activePlayer!!)
        val wall = putCreatureOnBattlefield(opp, reachWall.name)
        val equipment = putPermanentOnBattlefield(opp, shield)
        val host = if (equip) wall else putCreatureOnBattlefield(opp, reachWall.name)
        addComponent(equipment, AttachedToComponent(host))
        val declared = services.combatManager.declareBlockers(state, opp, mapOf(wall to listOf(attacker)))
        declared.error shouldBe null
        replaceState(declared.state)
        return Triple(wall, equipment, services.triggerDetector.detectTriggers(state, declared.events))
    }

    test("blocking a matching attacker fires once, aimed at that attacker, sourced from the attachment") {
        val d = driver()
        val attacker = d.attacker(bird.name)
        val (_, equipment, triggers) = d.blockWithShielded(attacker, flyerShield.name)
        val mine = triggers.filter { it.sourceId == equipment }
        mine shouldHaveSize 1
        mine.single().triggerContext.triggeringEntityId shouldBe attacker
    }

    test("blocking an attacker that doesn't match the filter doesn't trigger") {
        val d = driver()
        val attacker = d.attacker(bear.name)
        val (_, equipment, triggers) = d.blockWithShielded(attacker, flyerShield.name)
        triggers.filter { it.sourceId == equipment }.shouldBeEmpty()
    }

    test("a different creature blocking doesn't trigger the attachment") {
        val d = driver()
        val attacker = d.attacker(bird.name)
        val (_, equipment, triggers) = d.blockWithShielded(attacker, flyerShield.name, equip = false)
        triggers.filter { it.sourceId == equipment }.shouldBeEmpty()
    }

    test("the unfiltered attached form still fires once through the attachment path") {
        val d = driver()
        val attacker = d.attacker(bear.name)
        val (wall, equipment, triggers) = d.blockWithShielded(attacker, plainShield.name)
        val mine = triggers.filter { it.sourceId == equipment }
        mine shouldHaveSize 1
        mine.single().triggerContext.triggeringEntityId shouldBe wall
    }
})
