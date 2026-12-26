package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CreateAdditionalToken
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JoleneThePlunderQueen = card("Jolene, the Plunder Queen") {
    manaCost = "{2}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Human Warrior"
    power = 2
    toughness = 2
    oracleText = "Whenever a player attacks one or more of your opponents, that attacking player creates a Treasure " +
        "token.\n" +
        "If you would create one or more Treasure tokens, instead create those tokens plus an additional " +
        "Treasure token.\n" +
        "Sacrifice five Treasures: Put five +1/+1 counters on Jolene."

    triggeredAbility {
        trigger = Triggers.anOpponent.isAttacked()
        effect = Effects.CreateTreasure(controller = EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    replacementEffect(CreateAdditionalToken(
        additionalTokenType = "Treasure",
        inheritTapped = true,
        appliesTo = EventPattern.TokenCreationEvent(
            controller = Player.You,
            tokenFilter = GameObjectFilter.Artifact.withSubtype("Treasure")
        )
    ))

    activatedAbility {
        cost = Costs.SacrificeMultiple(5, GameObjectFilter.Artifact.withSubtype("Treasure"))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 5, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "73"
        artist = "Caroline Gariba"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/61c217d9-21d5-45ef-938a-138192a901f4.jpg?1783923350"
    }
}
