package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val StunningStrike = card("Stunning Strike") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Flash\n" +
        "Enchant creature\n" +
        "When this Aura enters, tap enchanted creature and remove it from combat.\n" +
        "As long as enchanted creature isn't legendary, it doesn't untap during its controller's untap step."

    keywords(Keyword.FLASH)

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Tap(EffectTarget.EnchantedCreature) then Effects.RemoveFromCombat(EffectTarget.EnchantedCreature)
    }

    staticAbility {
        ability = GrantKeyword(AbilityFlag.DOESNT_UNTAP.name, Filters.EnchantedCreature)
        condition = Conditions.EntityMatches(EffectTarget.EnchantedCreature, GameObjectFilter.Creature.nonlegendary())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "97"
        artist = "David Gaillet"
        imageUri = "https://cards.scryfall.io/normal/front/5/8/582dffab-2851-4498-ad69-c4d072617f32.jpg?1783922778"
    }
}
