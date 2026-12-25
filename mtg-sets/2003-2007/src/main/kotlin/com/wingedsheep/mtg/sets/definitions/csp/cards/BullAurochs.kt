package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BullAurochs = card("Bull Aurochs") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Aurochs"
    power = 2
    toughness = 1
    oracleText = "Trample\n" +
        "Whenever this creature attacks, it gets +1/+0 until end of turn for each other attacking Aurochs."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val others = DynamicAmounts.battlefield(
            Player.Each, GameObjectFilter.Permanent.withSubtype("Aurochs").attacking(), excludeSelf = true
        ).count()
        effect = Effects.ModifyStats(others, DynamicAmounts.fixed(0), EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "107"
        artist = "Kev Walker"
        flavorText = "The aurochs herd is content to graze—until the bull provides the dissenting urge to charge."
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2d59bd4a-006b-4dd8-ab33-d931196f3a8a.jpg?1783943331"
        ruling("2006-07-15", "Abilities of Aurochs care about other creatures that have creature type Aurochs, which includes (but is not limited to) the Ice Age card named Aurochs.")
    }
}
