package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player

val BalshanBeguiler = card("Balshan Beguiler") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature deals combat damage to a player, that player reveals the top two cards of " +
        "their library. You choose one of those cards and put it into their graveyard."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(2, Player.TriggeringPlayer), revealed = true)
            val chosen = chooseExactly(1, cards, prompt = "Choose a card to put into that player's graveyard")
            toGraveyard(chosen, Player.TriggeringPlayer)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "66"
        artist = "Ray Lago"
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5d977da2-4024-4c7b-b557-e89564f8d465.jpg?1783945264"
    }
}
