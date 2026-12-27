package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ShatteredEgo = card("Shattered Ego") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets -3/-0.\n" +
        "{3}{U}{U}: Put enchanted creature into its owner's library third from the top."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(-3, 0, GroupFilter.attachedCreature())
    }

    activatedAbility {
        cost = Costs.Mana("{3}{U}{U}")
        effect = Effects.PutIntoLibraryNthFromTop(EffectTarget.EnchantedCreature, positionFromTop = 2)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "62"
        artist = "Chris Cold"
        flavorText = "\"You can't even fathom the depths of your own insignificance.\"\n—Geyadrone Dihada"
        imageUri = "https://cards.scryfall.io/normal/front/1/9/191d1ab9-cd9e-4351-9acd-d7a57b963253.jpg?1783926871"
        ruling("2021-06-18", "As the last ability resolves, the enchanted creature is put into its owner's library. After it resolves, Shattered Ego is put into the graveyard from the battlefield.")
        ruling("2021-06-18", "If the enchanted creature's owner has two or fewer cards in their library, the enchanted creature is put on the bottom of their library as the last ability resolves.")
        ruling("2021-06-18", "The creature will be put into its owner's library even if Shattered Ego is no longer attached to it as the ability resolves.")
    }
}
