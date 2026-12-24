package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ScalelordReckoner = card("Scalelord Reckoner") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Dragon"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever a Dragon you control becomes the target of a spell or ability an opponent controls, " +
        "destroy target nonland permanent that player controls."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Any.youControl().withSubtype(Subtype.DRAGON)).becomesTarget(byOpponent = true)
        val t = target(TargetFilter(GameObjectFilter.NonlandPermanent.controlledByTriggeringPlayer()))
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Even Amundsen"
        flavorText = "The justice of dragons demands more than just an eye for an eye."
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c91c3606-d037-4b97-a7b6-ab1ed09bc976.jpg?1783935950"
        ruling("2017-08-25", "If the only nonland permanents on the battlefield are Scalelord Reckoners and Dragons controlled by players who control Scalelord Reckoners, any spell or ability that targets one of those Dragons will cause an infinite loop of triggered abilities and the game will immediately end in a draw.")
        ruling("2017-08-25", "Scalelord Reckoner's triggered ability resolves before the spell or ability that caused it to trigger. The ability will resolve even if that spell or ability is countered.")
    }
}
