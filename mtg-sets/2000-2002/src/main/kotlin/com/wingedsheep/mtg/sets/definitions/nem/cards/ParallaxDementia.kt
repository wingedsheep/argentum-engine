package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ParallaxDementia = card("Parallax Dementia") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Fading 1 (This enchantment enters with one fade counter on it. At the beginning of your upkeep, " +
        "remove a fade counter from it. If you can't, sacrifice it.)\n" +
        "Enchanted creature gets +3/+2.\n" +
        "When this Aura leaves the battlefield, destroy enchanted creature. That creature can't be " +
        "regenerated."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    keywordAbility(KeywordAbility.fading(1))

    staticAbility {
        ability = ModifyStats(3, 2)
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.Destroy(EffectTarget.EnchantedCreature, noRegenerate = true)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "62"
        artist = "Eric Peterson"
        imageUri = "https://cards.scryfall.io/normal/front/1/5/154789ac-bbea-467b-9655-76f378a53f40.jpg?1783945826"
    }
}
