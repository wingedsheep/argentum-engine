package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Snapping Creeper
 * {2}{G}
 * Creature — Plant
 * 2/3
 * Landfall — Whenever a land you control enters, this creature gains vigilance until end of turn.
 */
val SnappingCreeper = card("Snapping Creeper") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Plant"
    power = 2
    toughness = 3
    oracleText = "Landfall — Whenever a land you control enters, this creature gains vigilance until end of turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        effect = Effects.GrantKeyword(Keyword.VIGILANCE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "112"
        artist = "Cyril Van Der Haegen"
        flavorText = "Its vast network of roots and vines keeps it aware of distant dangers."
        imageUri = "https://cards.scryfall.io/normal/front/8/8/8860c3d5-8b93-4c52-b374-8814fb8546bd.jpg"
    }
}
