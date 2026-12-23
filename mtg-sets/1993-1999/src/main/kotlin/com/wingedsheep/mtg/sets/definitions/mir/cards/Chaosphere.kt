package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanOnlyBlockCreaturesWith
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Chaosphere = card("Chaosphere") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "World Enchantment"
    oracleText = "Creatures with flying can block only creatures with flying.\n" +
        "Creatures without flying have reach. (They can block creatures with flying.)"

    val flyers = GameObjectFilter.Creature.withKeyword(Keyword.FLYING)

    staticAbility {
        ability = CanOnlyBlockCreaturesWith(blockerFilter = flyers, filter = GroupFilter(flyers))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.REACH, GroupFilter(GameObjectFilter.Creature.withoutKeyword(Keyword.FLYING)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "164"
        artist = "Steve Luke"
        flavorText = "\"I dance the nothing dance, / Feet in the air, knives in the ground.\"\n—Femeref chant"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bd41cb92-578b-4fc8-b1e6-56604088fcd5.jpg?1783947082"
        ruling("2008-10-01", "This has the supertype world. When a world permanent enters, any world permanents that were already on the battlefield are put into their owners' graveyards. This is a state-based action called the \"world rule.\" The new world permanent stays on the battlefield. If two world permanents enter at the same time, they're both put into their owners' graveyards.")
    }
}
