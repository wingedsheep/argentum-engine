package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SpellweaverDuo = card("Spellweaver Duo") {
    manaCost = "{6}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 4
    toughness = 4
    oracleText = "Assist (Another player can pay up to {6} of this spell's cost.)\n" +
        "When this creature enters, you may return target tapped creature to its owner's hand."

    keywords(Keyword.ASSIST)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val creature = target(TargetFilter.TappedCreature)
        optional = true
        effect = Effects.ReturnToHand(creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "42"
        artist = "Steve Argyle"
        flavorText = "Synchronized spellweaving is a difficult but rewarding skill to master."
        imageUri = "https://cards.scryfall.io/normal/front/8/7/87ba22f6-5299-46c3-bd01-9140634e60ea.jpg?1783934864"
        ruling("2018-06-08", "If an effect allows a player to cast a spell spending mana “as though it were mana of any color” or “of any type,” that player must still pay for the colored mana in that spell’s total cost. That cost doesn’t become generic.")
        ruling("2018-06-08", "You may reveal a card with assist and discuss how to pay for it before you begin to cast the spell. Targets are chosen for that spell before you choose another player to help you pay for it and before that player has committed any mana to doing so.")
        ruling("2018-06-08", "Assist allows another player to pay for any amount of generic mana. If an effect changes the cost of the spell, the amount that player may pay will be more or less than the amount in the spell’s reminder text.")
        ruling("2018-06-08", "Only the generic mana portion of a spell’s cost can be paid with assist. Any colored mana costs must be paid by the spell’s controller, even if the assisting player paid mana of that color.")
    }
}
