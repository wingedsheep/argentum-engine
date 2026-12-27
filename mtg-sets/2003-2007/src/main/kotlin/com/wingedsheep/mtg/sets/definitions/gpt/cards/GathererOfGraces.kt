package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GathererOfGraces = card("Gatherer of Graces") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Druid"
    power = 1
    toughness = 2
    oracleText = "This creature gets +1/+1 for each Aura attached to it.\n" +
        "Sacrifice an Aura: Regenerate this creature."

    staticAbility {
        val auras = DynamicAmounts.aurasAttachedToSelf()
        ability = GrantDynamicStats(filter = GroupFilter.source(), powerBonus = auras, toughnessBonus = auras)
    }

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Enchantment.withSubtype(Subtype.AURA))
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "85"
        artist = "Heather Hudson"
        flavorText = "\"Garb is for common folk. I prefer to wear insight and zeal, ambition and flame.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/8/68d75367-88e7-44e6-9234-590dc143fd1d.jpg"
        ruling("2006-02-01", "The Aura you sacrifice doesn't have to be attached to Gatherer of Graces.")
        ruling("2006-02-01", "If Gatherer of Graces already has damage on it equal to its toughness minus 1, then sacrificing an Aura attached to it results in Gatherer of Graces being put into its owner's graveyard before the ability that would regenerate it resolves.")
    }
}
