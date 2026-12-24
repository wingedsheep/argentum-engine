package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ShuriTheBlackPanther = card("Shuri, the Black Panther") {
    manaCost = "{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Human Noble Hero"
    power = 2
    toughness = 3
    oracleText = "Lifelink\n" +
        "Whenever Shuri attacks, draw a card if you control three or more artifacts. Then if you control " +
        "six or more artifacts, creatures you control get +2/+2 until end of turn."

    keywords(Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.If(Conditions.YouControlAtLeast(3, GameObjectFilter.Artifact), Effects.DrawCards(1)) then
            Effects.If(Conditions.YouControlAtLeast(6, GameObjectFilter.Artifact), Patterns.Group.modifyStatsForAll(2, 2, GroupFilter.AllCreaturesYouControl))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "95"
        artist = "L.A. Draws"
        flavorText = "\"Monster! You've faced the muscle of Wakanda. Now face its claws.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bb9efb2e-3fe8-4f21-82c5-e089d835bdd5.jpg?1783903265"
    }
}
