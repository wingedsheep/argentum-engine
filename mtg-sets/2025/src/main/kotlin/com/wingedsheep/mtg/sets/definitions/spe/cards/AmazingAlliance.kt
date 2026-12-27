package com.wingedsheep.mtg.sets.definitions.spe.cards

import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val AmazingAlliance = card("Amazing Alliance") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Creatures you control get +1/+1.\n" +
        "Whenever you attack with one or more legendary creatures, you gain that much life."

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter.AllCreaturesYouControl)
    }

    triggeredAbility {
        trigger = Triggers.you.attacks(with = GameObjectFilter.Creature.legendary().youControl())
        effect = Effects.GainLife(DynamicAmounts.distinctEntitiesIn(CollectionSlot.TriggerCaptured))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "2"
        artist = "Filipe Pagliuso"
        flavorText = "\"You know, we should really do this more often.\"\n—Spider-Man, Peter Parker"
        imageUri = "https://cards.scryfall.io/normal/front/d/d/ddc2386e-18a4-49f0-9c08-da870dc6f96e.jpg?1783905375"
    }
}
