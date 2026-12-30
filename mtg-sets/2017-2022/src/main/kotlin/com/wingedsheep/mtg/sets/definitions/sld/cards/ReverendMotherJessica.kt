package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ReverendMotherJessica = card("Reverend Mother Jessica") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Noble Advisor"
    power = 2
    toughness = 2
    oracleText = "Prowess, prowess (Whenever you cast a noncreature spell, this creature gets +1/+1 until end of turn twice.)\n" +
        "Whenever Reverend Mother Jessica attacks, for each opponent, tap up to one target creature that player controls with lesser power and goad it. (Until your next turn, that creature attacks each combat if able and attacks a player other than you if able.)"

    prowess()
    prowess()

    triggeredAbility {
        trigger = Triggers.self.attacks()
        targets(
            TargetFilter(GameObjectFilter.Creature.opponentControls().powerLessThanEntity(EffectTarget.Self)),
            optional = true,
            dynamicMaxCount = DynamicAmounts.playerCount(Player.EachOpponent),
            differentControllers = true,
        )
        effect = Effects.ForEachTarget(
            Effects.Tap(EffectTarget.ContextTarget(0)),
            Effects.Goad(EffectTarget.ContextTarget(0))
        )
        description = "Whenever Reverend Mother Jessica attacks, for each opponent, tap up to one target creature that player controls with lesser power and goad it."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2913"
        artist = "Jodie Muir"
        flavorText = "\"Fear is the mind-killer.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9dd5c140-dbde-4d2a-b957-e832f759f073.jpg?1796205028"
    }
}
