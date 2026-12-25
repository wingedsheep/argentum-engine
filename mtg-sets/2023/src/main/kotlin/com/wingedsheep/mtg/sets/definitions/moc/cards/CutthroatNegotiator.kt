package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CutthroatNegotiator = card("Cutthroat Negotiator") {
    manaCost = "{2}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Creature — Orc Pirate"
    power = 4
    toughness = 3
    oracleText = "Parley — Whenever this creature attacks, each player reveals the top card of their library. For " +
        "each nonland card revealed this way, you create a tapped Treasure token. Then each player draws a " +
        "card."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val revealed = collectFrom(Player.Each) {
                gather(CardSource.TopOfLibrary(1), revealed = true)
            }
            val nonlands = filter(revealed, GameObjectFilter.Nonland)
            run(Effects.CreateTreasure(nonlands.count, tapped = true))
            run(Effects.DrawCards(1, EffectTarget.PlayerRef(Player.Each)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Lucas Graciano"
        flavorText = "\"Either you two figure out how to share, or I'm going to share these swords with the insides of your skulls.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/a/da250f2e-10f9-4626-af52-28ed70db94e5.jpg?1783917275"
        ruling("2023-04-14", "Except in some very unusual cases, the card each player reveals is the one they’ll draw.")
    }
}
