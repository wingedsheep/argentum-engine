package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SongOfSerenity = card("Song of Serenity") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Creatures that are enchanted can't attack or block."

    staticAbility {
        ability = CantAttack(GroupFilter(GameObjectFilter.Creature.enchanted()))
    }

    staticAbility {
        ability = CantBlock(GroupFilter(GameObjectFilter.Creature.enchanted()))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "125"
        artist = "DiTerlizzi"
        flavorText = "Heartwood brings peace in great symphonies where dryads conduct the trees through every note."
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2ba85b2f-37da-4595-9880-8e9f1ddbac09.jpg?1783946502"
    }
}
