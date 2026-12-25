package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AvenWarcraft = card("Aven Warcraft") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Creatures you control get +0/+2 until end of turn.\n" +
        "Threshold — If there are seven or more cards in your graveyard, choose a color. Creatures you control also gain protection from the chosen color until end of turn."

    spell {
        effect = Patterns.Group.modifyStatsForAll(0, 2, GroupFilter.AllCreaturesYouControl) then Effects.If(
            Conditions.CardsInGraveyardAtLeast(7),
            Effects.ChooseColorThen(
                Effects.ForEachInGroup(
                    GroupFilter.AllCreaturesYouControl,
                    Effects.GrantProtectionFromChosenColor(EffectTarget.IterationEntity),
                )
            ),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "2"
        artist = "Roger Raupp"
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1fd5d21a-b151-4fea-ac0d-6659af131bf9.jpg"
    }
}
