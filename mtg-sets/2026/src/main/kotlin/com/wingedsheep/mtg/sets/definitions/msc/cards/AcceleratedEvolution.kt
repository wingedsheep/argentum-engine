package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val AcceleratedEvolution = card("Accelerated Evolution") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Flash\n" +
        "Enchant creature you control\n" +
        "When this Aura enters, enchanted creature gains hexproof until end of turn. (It can't be the " +
        "target of spells or abilities your opponents control.)\n" +
        "Enchanted creature gets +2/+2."

    keywords(Keyword.FLASH)

    auraTarget = TargetObject(filter = TargetFilter.CreatureYouControl)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.GrantKeyword(Keyword.HEXPROOF, EffectTarget.EnchantedPermanent)
    }

    staticAbility {
        ability = ModifyStats(2, 2, Filters.EnchantedCreature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "711"
        artist = "Erikas Perl"
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2b13c4de-241c-4c34-a140-0b599c61226d.jpg?1783903042"
    }
}
