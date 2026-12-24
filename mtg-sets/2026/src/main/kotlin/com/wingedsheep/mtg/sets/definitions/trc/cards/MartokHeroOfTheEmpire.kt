package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MartokHeroOfTheEmpire = card("Martok, Hero of the Empire") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Klingon Warrior"
    power = 2
    toughness = 2
    oracleText = "Battlefront — Whenever you attack, put a +1/+1 counter on each of up to X target creatures you " +
        "control, where X is the number of opponents you attacked this turn."

    triggeredAbility {
        trigger = Triggers.you.attacks()
        effect = Effects.ForEachTargetOf(
            targets(TargetFilter.CreatureYouControl, optional = true, dynamicMaxCount = DynamicAmounts.opponentsAttackedThisTurn()),
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Pavel Kolomeyets"
        flavorText = "Noble blood may not have run in Martok's veins, but the blood of his enemies ran at his feet."
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a82df31f-aa4a-4356-ad20-d9642a76e7c0.jpg?1793196879"
        ruling("2026-10-07", "Battlefront abilities won't count an opponent if you attacked only planeswalkers that player controlled and/or battles that player protected and not the player themself.")
        ruling("2026-10-07", "Opponents you attacked this turn that left the game later in the turn are still counted by battlefront abilities. For example, if you attack three opponents and one of them loses the game as a result, then you cast Own the Day during your second main phase, it will cost {3} less to cast.")
    }
}
