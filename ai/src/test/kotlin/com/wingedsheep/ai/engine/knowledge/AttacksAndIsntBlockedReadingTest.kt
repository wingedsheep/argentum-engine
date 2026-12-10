package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.mtg.sets.MtgSetCatalog
import com.wingedsheep.sdk.scripting.EventPattern
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * "Attacks and isn't blocked" ([EventPattern.BecomesUnblockedEvent]) now carries a subject filter for
 * the ANY / OTHER binding ("whenever a Rogue you control attacks and isn't blocked, it gets +2/+1").
 * The readers match the event by type, so the old SELF shape (Merchant Ship) still reads as a
 * fight-only trigger, and the new filtered shape (Stinkdrinker Bandit) reads as a pump — but not as
 * one that only fires when the Bandit itself fights, since any Rogue you control can set it off.
 */
class AttacksAndIsntBlockedReadingTest : FunSpec({
    val catalog by lazy { MtgSetCatalog.all.flatMap { it.cards }.associateBy { it.name } }
    fun card(name: String) = catalog[name] ?: error("$name is not in the card catalog")

    test("the SELF shape still fires only in a fight") {
        val ship = card("Merchant Ship").script.triggeredAbilities
            .single { it.trigger is EventPattern.BecomesUnblockedEvent }
        ExpiringGrantWindow.firesOnlyInAFight(ship) shouldBe true
    }

    test("the filtered ANY shape reads as a pump that any matching attacker sets off") {
        val bandit = card("Stinkdrinker Bandit")
        CardIntentAnalyzer.analyze(bandit).tags shouldContain IntentTag.PUMP
        val trigger = bandit.script.triggeredAbilities.single()
        (trigger.trigger as EventPattern.BecomesUnblockedEvent).filter shouldBe
            com.wingedsheep.sdk.scripting.GameObjectFilter.Creature.withSubtype("Rogue").youControl()
        ExpiringGrantWindow.firesOnlyInAFight(trigger) shouldBe false
    }
})
