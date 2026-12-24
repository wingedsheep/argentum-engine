package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val IcemanAndFirestar = card("Iceman and Firestar") {
    manaCost = "{2}{U/R}{U/R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Mutant Hero"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever you cast a blue spell, tap up to one target creature.\n" +
        "Whenever you cast a red spell, you may discard a card. If you do, draw a card."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.BLUE))
        val t = target(TargetFilter.Creature, optional = true)
        effect = Effects.Tap(t)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.RED))
        effect = Effects.May(Effects.IfYouDo(Effects.Discard(1), Effects.DrawCards(1)))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "742"
        artist = "Tyler Jacobson"
        flavorText = "\"Aren't my friends amazing?\"\n—Spider-Man, Peter Parker"
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3dbc2d29-c56f-4c80-b671-24f39c8d80e5.jpg?1783903031"
    }
}
