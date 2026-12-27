package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BringDown = card("Bring Down") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Assist (Another player can pay up to {3} of this spell's cost.)\n" +
        "Destroy target creature with power 4 or greater."

    keywords(Keyword.ASSIST)

    spell {
        val victim = target(TargetFilter(GameObjectFilter.Creature.powerAtLeast(4)))
        effect = Effects.Destroy(victim)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "26"
        artist = "Filip Burburan"
        flavorText = "\"Big, wicked, and not too smart. Poor thing never stood a chance against us, dear.\"\n—Regna, to Krav"
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e18146f9-369c-41c8-8a1d-7737edd2c18e.jpg?1783934871"
        ruling("2018-06-08", "Only the generic mana portion of a spell’s cost can be paid with assist. Any colored mana costs must be paid by the spell’s controller, even if the assisting player paid mana of that color.")
        ruling("2018-06-08", "If an effect allows a player to cast a spell spending mana “as though it were mana of any color” or “of any type,” that player must still pay for the colored mana in that spell’s total cost. That cost doesn’t become generic.")
        ruling("2018-06-08", "You may reveal a card with assist and discuss how to pay for it before you begin to cast the spell. Targets are chosen for that spell before you choose another player to help you pay for it and before that player has committed any mana to doing so.")
        ruling("2018-06-08", "Assist allows another player to pay for any amount of generic mana. If an effect changes the cost of the spell, the amount that player may pay will be more or less than the amount in the spell’s reminder text.")
    }
}
