package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.OpponentsMustTargetSubtype
import com.wingedsheep.sdk.scripting.TransformPermanent
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val CoalitionFlag = card("Coalition Flag") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature you control\n" +
        "Enchanted creature is a Flagbearer.\n" +
        "While an opponent is choosing targets as part of casting a spell they control or activating an " +
        "ability they control, that player must choose at least one Flagbearer on the battlefield if able."

    auraTarget = TargetObject(filter = TargetFilter.CreatureYouControl)

    staticAbility {
        ability = TransformPermanent(setCreatureSubtypes = setOf("Flagbearer"))
    }

    staticAbility {
        ability = OpponentsMustTargetSubtype("Flagbearer")
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "2"
        artist = "Darrell Riche"
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0e417461-a230-4548-bcc1-71377487f21b.jpg?1783945358"
        ruling("2004-10-04", "If this card is ever on a creature you don’t control, it is put into the graveyard as a State-Based Action.")
    }
}
