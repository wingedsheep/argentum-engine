package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val SkyCycle = card("Sky Cycle") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Artifact — Vehicle"
    power = 4
    toughness = 3
    oracleText = "Flying\n" +
        "When this Vehicle enters, it deals X damage to up to one target creature, where X is twice the " +
        "number of Vehicles you control.\n" +
        "Crew 2 (Tap any number of creatures you control with total power 2 or more: This Vehicle becomes " +
        "an artifact creature until end of turn.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Creature, optional = true)
        effect = Effects.DealDamage(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Vehicle")).count() * 2, t
        )
    }

    keywordAbility(KeywordAbility.crew(2))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "704"
        artist = "Nathaniel Himawan"
        imageUri = "https://cards.scryfall.io/normal/front/5/4/544383c3-935b-4050-87e1-30f60ba29acd.jpg?1783903045"
    }
}
