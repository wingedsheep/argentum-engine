package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HornOfGreed = card("Horn of Greed") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever a player plays a land, that player draws a card."

    triggeredAbility {
        trigger = Triggers.anyPlayer.playsLand()
        effect = Effects.DrawCards(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "135"
        artist = "Jeff Miracola"
        flavorText = "\"Rath grows, and I am nourished.\"\n—Volrath"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/950660f9-b185-4979-a08b-cce4ec6ce07d.jpg?1783946539"
        ruling("2004-10-04", "Playing a land will trigger it, but putting a land onto the battlefield as part of an effect will not.")
    }
}
