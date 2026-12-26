package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Putrefaction = card("Putrefaction") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Whenever a player casts a green or white spell, that player discards a card."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(GameObjectFilter.Any.withAnyColor(Color.GREEN, Color.WHITE))
        effect = Patterns.Hand.discardCards(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "153"
        artist = "DiTerlizzi"
        flavorText = "\"Do you want to be alive or whole?\"\n—Ta-Karnst, Cho-Arrim healer"
        imageUri = "https://cards.scryfall.io/normal/front/6/5/65104b23-58a6-41c0-b887-90a3fb959289.jpg?1783945947"
    }
}
