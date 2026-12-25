package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MasterOfDeath = card("Master of Death") {
    manaCost = "{1}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Creature — Zombie Wizard"
    power = 3
    toughness = 1
    oracleText = "When this creature enters, surveil 2. (Look at the top two cards of your library, then put any " +
        "number of them into your graveyard and the rest on top of your library in any order.)\n" +
        "At the beginning of your upkeep, if this card is in your graveyard, you may pay 1 life. If you " +
        "do, return it to your hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Surveil(2)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        triggerZone = Zone.GRAVEYARD
        interveningIf = Conditions.SourceInZone(Zone.GRAVEYARD)
        effect = Effects.MayPay(Effects.PayLife(1), Effects.ReturnToHandFromGraveyard(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "205"
        artist = "John Stanko"
        flavorText = "Coming back from the dead, like most things, gets easier with practice."
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b9775175-6763-4826-afc8-dc520a235c36.jpg?1783926815"
        ruling("2024-01-12", "When you surveil, you may put all the cards you look at back on top of your library, you may put all of those cards into your graveyard, or you may put some of those cards on top and the rest of them into your graveyard.")
    }
}
