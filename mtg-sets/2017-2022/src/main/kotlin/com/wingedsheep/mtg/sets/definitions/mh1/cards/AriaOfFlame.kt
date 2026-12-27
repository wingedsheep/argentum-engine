package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AriaOfFlame = card("Aria of Flame") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, each opponent gains 10 life.\n" +
        "Whenever you cast an instant or sorcery spell, put a verse counter on this enchantment, then it deals damage equal to the number of verse counters on it to target player or planeswalker."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.GainLife(10, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.InstantOrSorcery)
        val t = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.AddCounters(CounterType.VERSE, 1, EffectTarget.Self) then
            Effects.DealDamage(DynamicAmounts.countersOnSelf(CounterType.VERSE), t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "118"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/95a96eb1-f87c-4b1d-82c7-f239bcbc62b8.jpg?1783933117"
        ruling("2019-06-14", "If Aria of Flame leaves the battlefield while its last ability is on the stack, use the number of verse counters it had on it immediately before it left the battlefield to determine how much damage it deals.")
        ruling("2019-06-14", "Aria of Flame’s last ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered.")
        ruling("2019-06-14", "In a Two-Headed Giant game, Aria of Flame’s first ability causes the opposing team to gain 20 life.")
        ruling("2019-06-14", "If the target player or planeswalker is an illegal target by the time Aria of Flame’s last ability tries to resolve, the ability doesn’t resolve. You don’t put a verse counter on Aria of Flame.")
    }
}
