package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ControlEnchantedPermanent
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val MindHarness = card("Mind Harness") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant red or green creature\n" +
        "Cumulative upkeep {1} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "You control enchanted creature."

    auraTarget = TargetObject(filter = TargetFilter(
        GameObjectFilter.Creature.withColor(Color.RED) or GameObjectFilter.Creature.withColor(Color.GREEN)
    ))
    cumulativeUpkeep(ManaCost.parse("{1}"))
    staticAbility { ability = ControlEnchantedPermanent }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "78"
        artist = "John Malloy"
        flavorText = "Centuries ago, Mangara won the loyalty of the Quirion not by ruling their minds but by supporting their independence."
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5bf17780-801d-4ab8-91f4-a803ede51395.jpg?1783947106"
    }
}
