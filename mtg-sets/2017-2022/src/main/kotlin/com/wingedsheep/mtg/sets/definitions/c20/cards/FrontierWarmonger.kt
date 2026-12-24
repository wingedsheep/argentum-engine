package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FrontierWarmonger = card("Frontier Warmonger") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Warrior"
    power = 4
    toughness = 4
    oracleText = "Whenever one or more creatures attack one of your opponents or a planeswalker they control, those " +
        "creatures gain menace until end of turn."

    triggeredAbility {
        trigger = Triggers.anyPlayer.attacksAPlayer(attacked = Player.EachOpponent, includePlaneswalkers = true)
        effect = Effects.ForEachInCollection(
            CollectionSlot.TriggerCaptured,
            Effects.GrantKeyword(Keyword.MENACE, EffectTarget.IterationEntity),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "52"
        artist = "Livia Prima"
        flavorText = "She cares little for leaders or loyalties, so long as the battle rages on."
        imageUri = "https://cards.scryfall.io/normal/front/2/3/233e1a27-c8d6-46de-a128-89791e7f2e9b.jpg?1783931214"
        ruling("2020-04-17", "Creatures your opponents control attacking one of your opponents will cause Frontier Warmonger's ability to trigger.")
    }
}
