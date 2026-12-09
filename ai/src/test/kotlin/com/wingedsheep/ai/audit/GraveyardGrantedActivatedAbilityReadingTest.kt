package com.wingedsheep.ai.audit

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.mtg.sets.MtgSetCatalog
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearthAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain

/**
 * "Each creature card in your graveyard has unearth {2}{B}" (Sedris, the Traitor King; Mishra,
 * Tamer of Mak Fawa): an activated ability granted to our own graveyard cards is ours to activate
 * from there, so it reads as its effect — the unearth's return as recursion. The same grant to an
 * opponent's graveyard is theirs, and reads as nothing of ours.
 */
class GraveyardGrantedActivatedAbilityReadingTest : FunSpec({

    val byName by lazy { MtgSetCatalog.all.flatMap { it.cards }.associateBy { it.name } }
    fun named(name: String) = byName[name] ?: error("'$name' is not in the corpus")

    test("unearth granted to the cards in our graveyard reads as recursion") {
        for (name in listOf("Sedris, the Traitor King", "Mishra, Tamer of Mak Fawa")) {
            CardIntentAnalyzer.analyze(named(name)).tags shouldContain IntentTag.RECURSION
        }
    }

    test("unearth granted to an opponent's graveyard is theirs") {
        val gift = card("Opponent Graveyard Grant Probe") {
            manaCost = "{4}"
            typeLine = "Enchantment"
            staticAbility {
                ability = GrantActivatedAbility(
                    unearthAbility(ManaCost.parse("{2}{B}")),
                    GroupFilter(GameObjectFilter.Creature.ownedByOpponent()),
                    recipientZone = Zone.GRAVEYARD,
                )
            }
        }
        CardIntentAnalyzer.analyze(gift).tags shouldNotContain IntentTag.RECURSION
    }
})
