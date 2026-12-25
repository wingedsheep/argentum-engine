package com.wingedsheep.mtg.sets.definitions.pz2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RampagingBrontodon = card("Rampaging Brontodon") {
    manaCost = "{5}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dinosaur"
    power = 7
    toughness = 7
    oracleText = "Trample\n" +
        "Whenever this creature attacks, it gets +1/+1 until end of turn for each land you control."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ModifyStats(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land).count(), DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land).count(), EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "70775"
        artist = "Lars Grant-West"
        flavorText = "Not even the tallest tree stands a chance against the underside of a dinosaur's foot."
        imageUri = "https://cards.scryfall.io/normal/front/8/3/8331fe9f-751e-4947-88de-d0aaae2895d6.jpg?1783933917"
    }
}
