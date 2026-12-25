package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CaptainMarvelShootingStar = card("Captain Marvel, Shooting Star") {
    manaCost = "{5}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Kree Hero"
    power = 6
    toughness = 6
    oracleText = "Flying\n" +
        "Whenever Captain Marvel enters or attacks, exile up to one target creature. That creature's " +
        "controller gains life equal to its power.\n" +
        "Whenever a creature other than Captain Marvel is exiled from the battlefield, you gain life equal " +
        "to its power."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        val t = target(TargetFilter.Creature, optional = true)
        effect = Effects.Exile(t) then Effects.GainLife(DynamicAmounts.powerOf(t), EffectTarget.TargetController)
    }

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature).leaves(to = Zone.EXILE)
        effect = Effects.GainLife(DynamicAmounts.triggeringPower())
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "589"
        artist = "PINDURSKI"
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bc52fc96-69ea-4eda-97ec-6f54014797c2.jpg?1783903085"
    }
}
