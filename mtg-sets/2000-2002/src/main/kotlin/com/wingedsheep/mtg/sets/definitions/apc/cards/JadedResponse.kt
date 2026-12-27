package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val JadedResponse = card("Jaded Response") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell if it shares a color with a creature you control."

    spell {
        val t = target(TargetFilter.SpellOnStack)
        effect = Effects.If(
            Conditions.TargetMatchesFilter(GameObjectFilter.Any.sharingColorWithPermanentYouControl(GameObjectFilter.Creature), t),
            Effects.CounterSpell()
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "26"
        artist = "Matt Cavotta"
        flavorText = "\"Calm down everyone; it's nothing we haven't seen before.\"\n—Sisay"
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6a9ab1f0-4e75-4165-85bc-6f838c221d6a.jpg?1783945353"
        ruling("2004-10-04", "It does not check colors until it resolves.")
    }
}
