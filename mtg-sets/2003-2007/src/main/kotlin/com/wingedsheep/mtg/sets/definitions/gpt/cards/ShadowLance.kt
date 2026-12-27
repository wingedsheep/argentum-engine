package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ShadowLance = card("Shadow Lance") {
    manaCost = "{W}"
    colorIdentity = "WB"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has first strike.\n" +
        "{1}{B}: Enchanted creature gets +2/+2 until end of turn."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantKeyword(Keyword.FIRST_STRIKE)
    }

    activatedAbility {
        cost = Costs.Mana("{1}{B}")
        effect = Effects.ModifyStats(2, 2, EffectTarget.EnchantedCreature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "14"
        artist = "Hideaki Takamura"
        flavorText = "Shadow lances are crafted from harvested souls. The more wicked the sinner, the keener the blade."
        imageUri = "https://cards.scryfall.io/normal/front/0/2/02b5590f-d964-49cb-8e2e-94b067112c8e.jpg"
    }
}
