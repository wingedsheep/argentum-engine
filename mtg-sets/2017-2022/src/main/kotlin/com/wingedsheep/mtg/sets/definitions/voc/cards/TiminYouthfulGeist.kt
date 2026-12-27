package com.wingedsheep.mtg.sets.definitions.voc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.partnerWith
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TiminYouthfulGeist = card("Timin, Youthful Geist") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Spirit"
    power = 3
    toughness = 4
    oracleText = "Partner with Rhoda, Geist Avenger (When this creature enters, target player may put Rhoda into " +
        "their hand from their library, then shuffle.)\n" +
        "Flying\n" +
        "At the beginning of each combat, tap up to one target creature."

    partnerWith("Rhoda, Geist Avenger")

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.BEGIN_COMBAT)
        val t = target(TargetFilter.Creature, optional = true)
        effect = Effects.Tap(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Randy Vargas"
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a3d4102e-b48c-4da8-b181-092c7ab1849a.jpg?1783925003"
    }
}
