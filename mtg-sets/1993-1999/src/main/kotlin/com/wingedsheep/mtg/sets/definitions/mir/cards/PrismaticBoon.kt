package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PrismaticBoon = card("Prismatic Boon") {
    manaCost = "{X}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Instant"
    oracleText = "Choose a color. X target creatures gain protection from the chosen color until end of turn."

    spell {
        targets(TargetFilter.Creature, exactly = DynamicAmounts.xValue())
        effect = Effects.ChooseColorThen(
            Effects.ForEachTarget(Effects.GrantProtectionFromChosenColor(EffectTarget.ContextTarget(0)))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "274"
        artist = "Thomas Gianni"
        flavorText = "\"How ironic that the greatest forge of civilization is battle.\"\n—Mangara"
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fb774a9b-d29f-4f41-9fb8-a0189205e16f.jpg?1783947050"
    }
}
