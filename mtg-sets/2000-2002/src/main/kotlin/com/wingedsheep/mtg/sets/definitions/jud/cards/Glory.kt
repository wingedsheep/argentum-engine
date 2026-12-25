package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Glory = card("Glory") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Incarnation"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "{2}{W}: Choose a color. Creatures you control gain protection from the chosen color until end of turn. Activate only if this card is in your graveyard."

    keywords(Keyword.FLYING)

    activatedAbility {
        activateFromZone = Zone.GRAVEYARD
        cost = Costs.Mana("{2}{W}")
        effect = Effects.ChooseColorThen(
            Effects.ForEachInGroup(
                GroupFilter.AllCreaturesYouControl,
                Effects.GrantProtectionFromChosenColor(EffectTarget.IterationEntity),
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Donato Giancola"
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a414f0e-b157-4570-8213-1c58a96bf7a5.jpg"
    }
}
