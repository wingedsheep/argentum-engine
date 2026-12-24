package com.wingedsheep.mtg.sets.definitions.voc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val PriestOfTheBlessedGraf = card("Priest of the Blessed Graf") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 2
    oracleText = "At the beginning of your end step, create X 1/1 white Spirit creature tokens with flying, where X " +
        "is the number of opponents who control more lands than you."

    val opponents = DynamicAmounts.countPlayersWith(
        Player.EachOpponent,
        Conditions.CompareAmounts(
            DynamicAmounts.landsYouControl(),
            ComparisonOperator.GT,
            DynamicAmounts.battlefield(Player.ControllerOfSource, GameObjectFilter.Land).count()
        )
    )

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = opponents,
            creatureTypes = setOf("Spirit"),
            colors = setOf(Color.WHITE),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/6/b/6bee4081-5d74-4cc2-ba2f-887bc8799513.jpg?1783924700"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "7"
        artist = "Irina Nordsol"
        flavorText = "The honored dead who lie in blessed grafs are not easily stirred, but the threat of eternal night called many from their rest."
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5b3947c1-f497-4407-ae29-287a490cceee.jpg?1783925007"
    }
}
