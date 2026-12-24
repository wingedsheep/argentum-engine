package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Glademuse = card("Glademuse") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 2
    toughness = 4
    oracleText = "Whenever a player casts a spell, if it's not their turn, that player draws a card."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts()
        interveningIf = Conditions.Not(Conditions.IsPlayersTurn(Player.TriggeringPlayer))
        effect = Effects.DrawCards(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "60"
        artist = "Ilse Gort"
        flavorText = "\"Rage can be heard throughout the world, but wisdom comes at a whisper.\"\n—Rielle, the Everwise"
        imageUri = "https://cards.scryfall.io/normal/front/8/9/89a40dc1-3bd8-4c7e-9446-5abc8c1f6995.jpg?1783931210"
        ruling("2020-04-17", "An ability that triggers when a player casts a spell resolves before the spell that caused it to trigger. It resolves even if that spell is countered.")
        ruling("2020-04-17", "Players can cast spells and activate abilities after the triggered ability resolves but before the spell that caused it to trigger does.")
    }
}
