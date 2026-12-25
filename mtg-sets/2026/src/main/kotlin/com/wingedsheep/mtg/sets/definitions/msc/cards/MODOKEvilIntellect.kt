package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val MODOKEvilIntellect = card("M.O.D.O.K., Evil Intellect") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Artifact Creature — Villain"
    power = 3
    toughness = 5
    oracleText = "Flying\n" +
        "Whenever you draw your second card each turn, target opponent sacrifices a nontoken creature of " +
        "their choice."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.drawsNth(2)
        val t = target(Targets.Opponent)
        effect = Effects.Sacrifice(GameObjectFilter.Creature.nontoken(), 1, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "509"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/d/e/de490be1-4b62-4dc8-ad00-55de74d501dd.jpg?1783903108"
    }
}
