package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BanesContingency = card("Bane's Contingency") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell. If that spell targets a commander you control, instead counter that spell, " +
        "scry 2, then draw a card."

    spell {
        val t = target(TargetFilter.SpellOnStack)
        effect = Effects.If(Conditions.EntityMatches(t, GameObjectFilter.Any.targetsMatching(GameObjectFilter.Permanent.commander().youControl())), Effects.CounterSpell() then Effects.Scry(2) then Effects.DrawCards(1), Effects.CounterSpell())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "57"
        artist = "Hector Ortiz"
        flavorText = "\"My whims dictate the fate of nations. Your pitiful mortal magic is no more significant than a gnat buzzing in my ear.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/9/19f81099-f657-4f7d-84ad-f472ae87d9c5.jpg?1783922796"
        ruling("2022-06-10", "A \"commander you control\" means a permanent on the battlefield that is a commander and is under your control. It can be your commander or one owned by another player. It doesn't refer to your commander in any other zone. Notably, if a player uses Bane's Contingency to counter a spell that would counter their commander, they do not scry or draw a card.")
    }
}
