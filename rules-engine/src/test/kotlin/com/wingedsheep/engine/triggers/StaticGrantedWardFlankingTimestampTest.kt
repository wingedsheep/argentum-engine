package com.wingedsheep.engine.triggers

import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantWard
import com.wingedsheep.sdk.scripting.LoseAllAbilities
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Ward and flanking that a static gives other creatures trigger exactly while the projected keyword
 * is there: lost to a later "loses all abilities", kept after an earlier one (CR 613.7).
 */
class StaticGrantedWardFlankingTimestampTest : FunSpec({
    fun static(name: String, type: String, text: String, ability: StaticAbility) = card(name) {
        typeLine = type
        oracleText = text
        staticAbility { this.ability = ability }
    }

    val mine = GroupFilter(GameObjectFilter.Creature.youControl())
    val mute = static("Ward Mute", "Enchantment", "All creatures lose all abilities.", LoseAllAbilities(GroupFilter(Filters.Creature)))
    val wardLord = static("Ward Lord", "Enchantment", "Creatures you control have ward—Pay 1 life.", GrantWard(WardCost.Life(1), mine))
    val wardAura = static("Ward Aura", "Enchantment — Aura", "Enchanted creature has ward—Pay 1 life.",
        GrantWard(WardCost.Life(1), GroupFilter.attachedCreature()))
    val flankLord = static("Flank Lord", "Enchantment", "Creatures you control have flanking.", GrantKeyword(Keyword.FLANKING, mine))

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(mute, wardLord, wardAura, flankLord))
        initMirrorMatch(Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    /** Puts the two permanents in the order asked, enchanting [bears] when [granter] is an Aura. */
    fun GameTestDriver.arrange(granter: String, bears: EntityId, removedLater: Boolean) {
        val me = activePlayer!!
        fun grant() {
            val id = putPermanentOnBattlefield(me, granter)
            if (granter == wardAura.name) replaceState(state.updateEntity(id) { it.with(AttachedToComponent(bears)) })
        }
        if (!removedLater) putPermanentOnBattlefield(me, mute.name)
        grant()
        if (removedLater) putPermanentOnBattlefield(me, mute.name)
    }

    for (granter in listOf(wardLord.name, wardAura.name)) for (faceDown in listOf(false, true)) {
        test("$granter, face down $faceDown: ward triggers only when granted after the removal") {
            for (removedLater in listOf(false, true)) {
                val d = driver()
                val me = d.activePlayer!!
                val opponent = d.getOpponent(me)
                val bears = d.putCreatureOnBattlefield(me, "Grizzly Bears")
                if (faceDown) d.replaceState(d.state.updateEntity(bears) { it.with(FaceDownComponent) })
                d.arrange(granter, bears, removedLater)
                d.passPriority(me)
                d.giveMana(opponent, Color.RED, 1)
                d.castSpell(opponent, d.putCardInHand(opponent, "Lightning Bolt"), listOf(bears)).error shouldBe null
                withClue("removed later: $removedLater") {
                    d.state.projectedState.hasKeyword(bears, Keyword.WARD) shouldBe !removedLater
                    d.stackSize shouldBe if (removedLater) 1 else 2
                }
            }
        }
    }

    test("flanking triggers only when granted after the removal") {
        for (removedLater in listOf(false, true)) {
            val d = driver()
            val me = d.activePlayer!!
            val opponent = d.getOpponent(me)
            val bears = d.putCreatureOnBattlefield(me, "Grizzly Bears")
            d.removeSummoningSickness(bears)
            val blocker = d.putCreatureOnBattlefield(opponent, "Grizzly Bears")
            d.arrange(flankLord.name, bears, removedLater)
            d.passPriorityUntil(Step.DECLARE_ATTACKERS)
            d.declareAttackers(me, listOf(bears), opponent).error shouldBe null
            d.passPriorityUntil(Step.DECLARE_BLOCKERS)
            d.declareBlockers(opponent, mapOf(blocker to listOf(bears))).error shouldBe null
            withClue("removed later: $removedLater") { d.stackSize shouldBe if (removedLater) 0 else 1 }
        }
    }
})
