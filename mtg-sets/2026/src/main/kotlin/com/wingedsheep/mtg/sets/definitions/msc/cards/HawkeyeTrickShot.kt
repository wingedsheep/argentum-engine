package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HawkeyeTrickShot = card("Hawkeye, Trick Shot") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Archer Hero"
    power = 3
    toughness = 4
    oracleText = "Reach, first strike\n" +
        "Whenever Hawkeye or another Hero you control enters, it deals damage equal to the number of " +
        "Heroes you control to any target."

    keywords(Keyword.REACH, Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.another(GameObjectFilter.Permanent.youControl().withSubtype("Hero")).enters())
        val t = target(Targets.Any)
        effect = Effects.DealDamage(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.youControl().withSubtype("Hero")).count(), t, damageSource = EffectTarget.TriggeringEntity
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "506"
        artist = "Thanh Tuấn"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0f05832a-395e-44ba-8e1b-1488c3960343.jpg?1783903109"
    }
}
