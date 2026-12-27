package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.PreventionScope
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GuardDogs = card("Guard Dogs") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Dog"
    power = 2
    toughness = 2
    oracleText = "{2}{W}, {T}: Choose a permanent you control. Prevent all combat damage target creature would deal " +
        "this turn if it shares a color with that permanent."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{W}"), Costs.Tap)
        val creature = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val yours = gather(GameObjectFilter.Permanent.youControl())
            val chosen = chooseExactly(1, yours, prompt = "Choose a permanent you control", useTargetingUI = true)
            ifThen(Conditions.TargetMatchesFilter(GameObjectFilter.Any.sharingColorWith(chosen.asTarget), creature)) {
                run(Effects.PreventAllDamageDealtBy(creature, scope = PreventionScope.CombatOnly))
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "5"
        artist = "Mike Raabe"
        flavorText = "\"A good guard is alert. A great guard is also loyal.\"\n—Benalish kennelmaster"
        imageUri = "https://cards.scryfall.io/normal/front/b/a/ba32eee7-10ba-4f0b-8a87-c3ecfa22ae41.jpg?1783945630"
        ruling("2004-10-04", "You choose the target on activation and choose the permanent which is compared for color on resolution.")
        ruling("2004-10-04", "You only check colors on resolution and not later when the damage prevention actually is applied.")
    }
}
