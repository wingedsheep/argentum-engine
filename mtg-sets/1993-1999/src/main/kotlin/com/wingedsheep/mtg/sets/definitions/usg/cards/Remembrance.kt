package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Remembrance = card("Remembrance") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever a nontoken creature you control dies, you may search your library for a card with the " +
        "same name as that creature, reveal it, put it into your hand, then shuffle."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.nontoken().youControl()).dies()
        effect = Effects.May(Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Any.sharingNameWith(EffectTarget.TriggeringEntity),
            destination = SearchDestination.HAND,
            reveal = true
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Val Mayerik"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/556d334e-3ac9-45b0-98d2-aff49ada0f75.jpg?1783946370"
        ruling("2010-03-01", "If a card which is a creature only due to an effect goes to the graveyard, you can search for another copy of that card even though the card in your library won’t be a creature card.")
        ruling("2004-10-04", "If a copy card goes to the graveyard under this effect, you get to look for another copy of the card it was copying. This is because a copy card actually takes on the name and initial characteristics of what it copies.")
        ruling("2004-10-04", "Because the “search” requires you to find a card with certain characteristics, you don’t have to find the card if you don’t want to.")
    }
}
