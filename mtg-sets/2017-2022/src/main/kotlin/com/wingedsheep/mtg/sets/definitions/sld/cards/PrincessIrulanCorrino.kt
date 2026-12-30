package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PrincessIrulanCorrino = card("Princess Irulan Corrino") {
    manaCost = "{1}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Creature — Human Noble Advisor"
    power = 3
    toughness = 3
    oracleText = "Whenever you draw your second card each turn, you gain 2 life.\n" +
        "Whenever an opponent draws their second card each turn, they lose 2 life.\n" +
        "{T}: You and target opponent each draw two cards."

    triggeredAbility {
        trigger = Triggers.you.drawsNth(2)
        effect = Effects.GainLife(2)
    }

    triggeredAbility {
        trigger = Triggers.anOpponent.drawsNth(2)
        effect = Effects.LoseLife(2, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    activatedAbility {
        cost = Costs.Tap
        val opponent = target(Targets.Opponent)
        // CR 121.2c: each participant completes their draws in active-player order.
        effect = Effects.ForEachPlayer(Player.ActivePlayerFirst, Effects.If(
            condition = Conditions.Any(
                Conditions.PlayerIs(Player.You, Player.ControllerOfSource),
                Conditions.PlayerIs(Player.You, opponent.asPlayer),
            ),
            then = Effects.DrawCards(2)
        ))
        description = "{T}: You and target opponent each draw two cards."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2919"
        artist = "Jodie Muir"
        flavorText = "\"You underestimate the power of faith.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/3/63d31118-94db-43c0-822e-ec7f84de2cea.jpg?1796205051"
    }
}
