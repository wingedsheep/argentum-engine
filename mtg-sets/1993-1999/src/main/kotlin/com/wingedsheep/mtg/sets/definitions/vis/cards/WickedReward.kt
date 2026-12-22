package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val WickedReward = card("Wicked Reward") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "As an additional cost to cast this spell, sacrifice a creature.\n" +
        "Target creature gets +4/+2 until end of turn."

    additionalCost(Costs.additional.SacrificePermanent(GameObjectFilter.Creature))

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(4, 2, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "75"
        artist = "D. Alexander Gregory"
        flavorText = "\"The blood on my hands is merely proof of my ambition.\"\n—Kaervek"
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee32f8ba-3547-4913-a555-d43ee2978ba9.jpg?1783946990"
        ruling("2013-04-15", "You must sacrifice exactly one creature to cast this spell; you cannot cast it without sacrificing a creature, and you cannot sacrifice additional creatures.")
        ruling("2013-04-15", "Players can only respond once this spell has been cast and all its costs have been paid. No one can try to destroy the creature you sacrificed to prevent you from casting this spell.")
    }
}
