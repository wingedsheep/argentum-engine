package com.wingedsheep.mtg.sets.definitions.isd.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Wreath of Geists
 * {G}
 * Enchantment — Aura
 * Enchant creature
 * Enchanted creature gets +X/+X, where X is the number of creature cards in your graveyard.
 *
 * "Your graveyard" is the Aura controller's, even when it enchants an opponent's creature: the
 * dynamic amount is evaluated with the Aura as source, so `Player.You` is the Aura's controller.
 */
val WreathOfGeists = card("Wreath of Geists") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +X/+X, where X is the number of creature cards in your graveyard."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.attachedCreature(),
            powerBonus = DynamicAmounts.creatureCardsInYourGraveyard(),
            toughnessBonus = DynamicAmounts.creatureCardsInYourGraveyard()
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "211"
        artist = "Jason A. Engle"
        flavorText = "Before you travel the woods of Kessig, first get permission from those who died trying."
        imageUri = "https://cards.scryfall.io/normal/front/7/6/7604e22e-1f29-4a8f-b887-b18f43e3745e.jpg?1783940906"
        ruling("2011-09-22", "The value of X is constantly updated as creature cards are put into or removed from your graveyard.")
    }
}
