package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EivorBattleReady = card("Eivor, Battle-Ready") {
    manaCost = "{3}{R}{W}"
    colorIdentity = "RW"
    typeLine = "Legendary Creature — Human Assassin Warrior"
    power = 5
    toughness = 5
    oracleText = "Vigilance (Attacking doesn't cause this creature to tap.)\n" +
        "Haste (This creature can attack as soon as it comes under your control.)\n" +
        "Whenever Eivor attacks, it deals damage equal to the number of Equipment you control to each opponent."

    keywords(Keyword.VIGILANCE, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.DealDamage(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype(Subtype.EQUIPMENT)).count(),
            EffectTarget.PlayerRef(Player.EachOpponent)
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "274"
        artist = "Fajareka Setiawan"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/4242961d-87e8-4dd2-bdea-5d765a5cf136.jpg?1783910900"
    }
}
