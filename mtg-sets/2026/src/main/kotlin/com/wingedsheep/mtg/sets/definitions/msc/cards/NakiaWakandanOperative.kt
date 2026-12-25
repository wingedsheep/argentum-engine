package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val NakiaWakandanOperative = card("Nakia, Wakandan Operative") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Warrior Hero"
    power = 3
    toughness = 3
    oracleText = "Reach\n" +
        "Whenever your commander enters, you become the monarch.\n" +
        "{2}, {T}: Put two +1/+1 counters on target creature or Vehicle. Activate only as a sorcery."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.commander().ownedByYou()).enters()
        effect = Effects.BecomeMonarch()
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        val t = target(TargetFilter(GameObjectFilter.Creature or GameObjectFilter.Any.withSubtype("Vehicle")))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, t)
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "69"
        artist = "Mateus Manhanini"
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6cd88c80-a445-4f88-95e3-e370620c90fc.jpg?1796744765"
    }
}
