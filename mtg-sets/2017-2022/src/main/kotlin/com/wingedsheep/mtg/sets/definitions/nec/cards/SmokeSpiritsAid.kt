package com.wingedsheep.mtg.sets.definitions.nec.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SmokeSpiritsAid = card("Smoke Spirits' Aid") {
    manaCost = "{X}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "For each of up to X target creatures, create a red Aura enchantment token named Smoke Blessing " +
        "attached to that creature. Those tokens have enchant creature and \"When enchanted creature dies, " +
        "it deals 1 damage to its controller and you create a Treasure token.\""

    spell {
        targets(TargetFilter.Creature, optional = true, dynamicMaxCount = DynamicAmounts.xValue())
        effect = Effects.ForEachTarget(
            Effects.CreateAuraToken("Smoke Blessing", EffectTarget.ContextTarget(0))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Uriah Voth"
        imageUri = "https://cards.scryfall.io/normal/front/e/4/e492a245-46ba-438e-8d81-4626faa49bff.jpg?1783923991"
        ruling("2022-02-18", "If a Smoke Blessing that would be created by Smoke Spirits' Aid can't be attached to that creature for any reason, the token isn't created.")
    }
}
