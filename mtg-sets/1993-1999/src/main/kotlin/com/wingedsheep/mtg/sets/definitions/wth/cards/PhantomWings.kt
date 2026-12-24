package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val PhantomWings = card("Phantom Wings") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has flying.\n" +
        "Sacrifice this Aura: Return enchanted creature to its owner's hand."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility { ability = GrantKeyword(Keyword.FLYING) }

    activatedAbility {
        cost = Costs.SacrificeSelf
        effect = Effects.ReturnToHand(EffectTarget.EnchantedCreature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "49"
        artist = "Una Fricker"
        flavorText = "\"But you *said* 'when goats fly!'\" Squee whined."
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a0db4c6c-aa51-487b-a591-78d93c67c775.jpg?1783946739"
    }
}
