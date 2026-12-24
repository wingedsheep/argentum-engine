package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KaustEyesOfTheGlade = card("Kaust, Eyes of the Glade") {
    manaCost = "{R/W}{G}"
    colorIdentity = "WRG"
    typeLine = "Legendary Creature — Dryad Detective"
    power = 2
    toughness = 2
    oracleText = "Whenever a creature you control that was turned face up this turn deals combat damage to a " +
        "player, draw a card.\n" +
        "{T}: Turn target face-down attacking creature you control face up."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().turnedFaceUpThisTurn()).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.DrawCards(1)
    }

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.CreatureYouControl.faceDown().attacking())
        effect = Effects.TurnFaceUp(t)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "Volkan Baǵa"
        flavorText = "If you think you're being watched, you're probably right."
        imageUri = "https://cards.scryfall.io/normal/front/6/4/648c15d1-a2a2-4f59-9b0a-5448be3e990f.jpg?1783913056"
        ruling("2024-02-02", "The creature must have been turned face up before dealing combat damage to a player for Kaust, Eyes of the Glade’s first ability to trigger.")
    }
}
