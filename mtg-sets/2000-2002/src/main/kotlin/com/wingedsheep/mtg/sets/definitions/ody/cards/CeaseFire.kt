package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val CeaseFire = card("Cease-Fire") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Target player can't cast creature spells this turn.\n" +
        "Draw a card."

    spell {
        val t = target(Targets.Player)
        effect = Effects.CantCastSpells(t, spellFilter = GameObjectFilter.Creature) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "14"
        artist = "Darrell Riche"
        flavorText = "When the crimson fades from the magical embers, a final wisp of smoke will rise. Soon after, hostilities will begin anew."
        imageUri = "https://cards.scryfall.io/normal/front/1/6/1646c998-aee5-497f-bd75-24ced1dabef9.jpg?1783945281"
        ruling("2004-10-04", "This spell will not counter any creature spells on the stack. It only prevents new creature spells from being cast after it resolves.")
    }
}
