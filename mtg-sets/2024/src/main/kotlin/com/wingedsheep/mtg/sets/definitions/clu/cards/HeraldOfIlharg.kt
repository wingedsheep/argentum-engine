package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HeraldOfIlharg = card("Herald of Ilharg") {
    manaCost = "{2}{R}{G}"
    colorIdentity = "GR"
    typeLine = "Creature — Boar Beast"
    power = 3
    toughness = 3
    oracleText = "Trample\n" +
        "Whenever you cast a creature spell, put two +1/+1 counters on this creature. If that spell has mana value 5 or greater, this creature deals damage equal to the number of counters on it to each opponent."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.Self) then
            Effects.If(
                Conditions.TriggeringSpellMatches(GameObjectFilter.Any.manaValueAtLeast(5)),
                Effects.DealDamage(DynamicAmounts.countersOnSelf(null), EffectTarget.PlayerRef(Player.EachOpponent))
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/90d0d1e6-adb1-4d37-94f5-d80aab7e65b8.jpg?1783912574"
        ruling("2024-02-02", "If Herald of Ilharg leaves the battlefield before its last ability resolves, use the number of counters that were on Herald of Ilharg as it last existed on the battlefield to determine how much damage to deal.")
        ruling("2024-02-02", "Herald of Ilharg's last ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered.")
    }
}
