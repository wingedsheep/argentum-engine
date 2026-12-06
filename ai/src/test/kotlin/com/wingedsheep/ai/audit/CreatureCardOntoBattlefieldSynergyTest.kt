package com.wingedsheep.ai.audit

import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.mtg.sets.MtgSetCatalog
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain

/**
 * "You may put a creature card from among them onto the battlefield" (Summoning Trap, Web of Life
 * and Destiny) is a creature of ours entering: it feeds [SynergyAxis.CREATURES_ENTER] like a token
 * maker does. Putting a land card onto the battlefield, or a creature card into hand, doesn't.
 */
class CreatureCardOntoBattlefieldSynergyTest : FunSpec({

    val byName by lazy { MtgSetCatalog.all.flatMap { it.cards }.associateBy { it.name } }

    test("putting a looked-at creature card onto the battlefield feeds creatures entering") {
        for (name in listOf("Summoning Trap", "Web of Life and Destiny")) {
            val def = byName[name] ?: error("$name is not in the corpus")
            SynergyAxes.of(def).feeds shouldContain SynergyAxis.CREATURES_ENTER
        }
    }

    fun probe(name: String, filter: GameObjectFilter, zone: Zone) = card(name) {
        manaCost = "{3}"
        typeLine = "Sorcery"
        spell {
            effect = Patterns.Library.lookAtTopAndTakeMatching(
                count = DynamicAmount.Fixed(5),
                filter = filter,
                prompt = "Choose a card",
                keepDestination = CardDestination.ToZone(zone)
            )
        }
    }

    test("a land card onto the battlefield, or a creature card into hand, feeds no creature entering") {
        SynergyAxes.of(probe("Land Drop Probe", GameObjectFilter.Land, Zone.BATTLEFIELD)).feeds shouldNotContain
            SynergyAxis.CREATURES_ENTER
        SynergyAxes.of(probe("Creature Tutor Probe", GameObjectFilter.Creature, Zone.HAND)).feeds shouldNotContain
            SynergyAxis.CREATURES_ENTER
    }
})
