package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val VampireCharmseeker = card("Vampire Charmseeker") {
    manaCost = "{6}{U}{B}"
    colorIdentity = "BU"
    typeLine = "Creature — Vampire Wizard"
    power = 3
    toughness = 4
    oracleText = "Assist (Another player can pay up to {6} of this spell's cost.)\n" +
        "Flying\n" +
        "When this creature enters, return target instant, sorcery, or creature card from a graveyard to its owner's hand."

    keywords(Keyword.ASSIST, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val card = target(
            TargetFilter(GameObjectFilter.InstantOrSorcery or GameObjectFilter.Creature, zone = Zone.GRAVEYARD)
        )
        effect = Effects.ReturnToHand(card)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "78"
        artist = "Manuel Castañón"
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d26a4969-410c-4402-889e-d3623e1cb57c.jpg?1783934851"
        ruling("2018-06-08", "Assist allows another player to pay for any amount of generic mana. If an effect changes the cost of the spell, the amount that player may pay will be more or less than the amount in the spell’s reminder text.")
        ruling("2018-06-08", "You may reveal a card with assist and discuss how to pay for it before you begin to cast the spell. Targets are chosen for that spell before you choose another player to help you pay for it and before that player has committed any mana to doing so.")
        ruling("2018-06-08", "If an effect allows a player to cast a spell spending mana “as though it were mana of any color” or “of any type,” that player must still pay for the colored mana in that spell’s total cost. That cost doesn’t become generic.")
        ruling("2018-06-08", "Only the generic mana portion of a spell’s cost can be paid with assist. Any colored mana costs must be paid by the spell’s controller, even if the assisting player paid mana of that color.")
    }
}
