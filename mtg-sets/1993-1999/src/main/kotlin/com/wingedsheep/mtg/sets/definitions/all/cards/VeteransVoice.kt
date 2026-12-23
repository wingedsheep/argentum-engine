package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val VeteransVoice = card("Veteran's Voice") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature you control\n" +
        "Tap enchanted creature: Target creature other than the creature tapped this way gets +2/+1 until " +
        "end of turn. Activate only if enchanted creature is untapped."

    auraTarget = TargetObject(filter = TargetFilter.CreatureYouControl)

    activatedAbility {
        cost = Costs.TapAttachedCreature
        val t = target(TargetFilter(GameObjectFilter.Creature.notAttachedToBySource()))
        effect = Effects.ModifyStats(2, 1, t)
        description = "Tap enchanted creature: Target creature other than the creature tapped this way gets +2/+1 until end of turn. Activate only if enchanted creature is untapped."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "84a"
        artist = "Andi Rusu"
        flavorText = "\"Good soldiers rely first upon their training, then upon their instincts.\"\n—King Darien of Kjeldor"
        imageUri = "https://cards.scryfall.io/normal/front/9/3/93babf85-eb13-4e06-b45b-8927791bcde5.jpg?1783947174"
        ruling("2004-10-04", "Is put into its owner’s graveyard if you lose control of the creature.")
    }
}
