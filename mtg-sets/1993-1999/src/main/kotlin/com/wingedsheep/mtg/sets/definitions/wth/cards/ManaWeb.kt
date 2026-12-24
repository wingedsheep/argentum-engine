package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CollectionFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ManaWeb = card("Mana Web") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever a land an opponent controls is tapped for mana, tap all lands that player controls that " +
        "could produce any type of mana that land could produce."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.opponentControls()).tappedForMana()
        effect = Effects.Pipeline {
            val lands = gather(GameObjectFilter.Land, player = Player.ControllerOfTriggeringEntity)
            val matching = filter(lands, CollectionFilter.SharesManaTypeWith(EffectTarget.TriggeringEntity))
            run(Effects.TapCollection(matching))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "152"
        artist = "Hannibal King"
        imageUri = "https://cards.scryfall.io/normal/front/2/c/2c72ec90-dacc-496f-a7f5-f18bfce5eb3e.jpg?1783946714"
        ruling("2008-04-01", "When a land an opponent controls is tapped for mana, this card checks which types of mana (white, blue, black, red, green, or colorless) that land could produce using any of its mana abilities, not merely the one the player just used. Then it checks which lands that player controls have abilities that could produce any of those types of mana. Then it taps those lands.")
        ruling("2008-04-01", "The lands that are tapped by Mana Web’s ability don’t produce mana as a result.")
        ruling("2008-04-01", "The opponent can tap their lands for mana in response to Mana Web’s ability triggering.")
    }
}
