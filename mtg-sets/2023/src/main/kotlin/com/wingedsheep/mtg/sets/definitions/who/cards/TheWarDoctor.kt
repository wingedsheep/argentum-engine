package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheWarDoctor = card("The War Doctor") {
    manaCost = "{2}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Time Lord Doctor"
    power = 3
    toughness = 5
    oracleText = "Whenever one or more other permanents phase out and whenever one or more other cards are put into " +
        "exile from anywhere, put a time counter on The War Doctor.\n" +
        "Whenever The War Doctor attacks, it deals damage equal to the number of time counters on it to " +
        "any target. If a creature dealt damage this way would die this turn, exile it instead."

    triggeredAbility {
        trigger = Triggers.oneOrMoreOther(GameObjectFilter.Permanent).phaseOut()
        effect = Effects.AddCounters(CounterType.TIME, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Any).putIntoExile(from = Zone.entries.toSet())
        effect = Effects.AddCounters(CounterType.TIME, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(Targets.Any)
        effect = Effects.DealDamage(DynamicAmounts.countersOnSelf(CounterType.TIME), t) then Effects.If(Conditions.TargetMatchesFilter(GameObjectFilter.Creature, t), Effects.MarkExileOnDeath(t))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "167"
        artist = "Lixin Yin"
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a51472c-b61f-4d31-8753-a9ec90d12889.jpg?1783914620"
        ruling("2023-10-13", "You choose the target of the second ability as it attacks. The number of time counters is checked at the time the ability resolves. If The War Doctor has left the battlefield by that time, use the number of time counters it had on it the last time it was on the battlefield to determine how much damage it deals to that target.")
        ruling("2023-10-13", "If The War Doctor phases out at the same time as any other permanents, its first ability won't trigger.")
        ruling("2023-10-13", "Neither \"Time\" nor \"Lord\" are creature types. Some older cards were printed with the subtype \"Lord,\" but all of those cards have updated Oracle card text that removed that type.")
        ruling("2023-10-13", "If an effect instructs you to choose a creature type, you may choose Time Lord.")
        ruling("2023-10-13", "Unlike other creature types in Magic that are each only one word, the two words \"Time Lord\" represent a single creature subtype. Time Lord is the only two-word creature type.")
    }
}
