package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SphinxOfTheRevelation = card("Sphinx of the Revelation") {
    manaCost = "{3}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Artifact Creature — Sphinx"
    power = 4
    toughness = 5
    oracleText = "Flying, lifelink\n" +
        "Whenever you gain life, you get that many {E} (energy counters).\n" +
        "{W}{U}{U}, {T}, Pay X {E}: Draw X cards."

    keywords(Keyword.FLYING, Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.you.gainsLife()
        effect = Effects.AddDynamicCounters(CounterType.ENERGY, DynamicAmounts.triggerLifeGained(), EffectTarget.Controller)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}{U}{U}"), Costs.Tap, Costs.PayPlayerCounters(CounterType.ENERGY, DynamicAmounts.xValue()))
        effect = Effects.DrawCards(DynamicAmounts.xValue())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "75"
        artist = "Maxime Minard"
        flavorText = "Crafted from absolute law. Enforcer of absolute order."
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cde649e6-1582-4f77-8cff-dcc477140d67.jpg?1783911416"
        ruling("2024-06-07", "Some triggered abilities state that you \"may pay\" a certain amount of {E}. You can't pay that amount multiple times to multiply the effect. You simply choose whether or not to pay that amount of {E} as the ability resolves.")
        ruling("2024-06-07", "Keep track of how many energy counters each player has. Potential ways to track this include writing theme down on paper or using dice, but any method that is clear and mutually agreeable is fine. (At higher levels of tournament play, dice may not be allowed for tracking counters that players have.)")
        ruling("2024-06-07", "Energy counters are a kind of counter that a player may have. They're not associated with any specific permanents.")
        ruling("2024-06-07", "Energy counters aren't mana. They don't go away as steps, phases, and turns end, and effects that add mana \"of any type\" can't give you energy counters.")
        ruling("2024-06-07", "Some spells and abilities that give you {E} may require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won't resolve. You won't get any {E}.")
        ruling("2024-06-07", "If a spell or ability with one or more targets states that you \"may pay\" some amount of {E}, and each permanent that it targets has become an illegal target, the spell or ability won't resolve. You can't pay any {E} even if you want to.")
        ruling("2024-06-07", "Each creature with lifelink dealing combat damage causes a separate life-gaining event. For example, if two creatures you control with lifelink deal combat damage at the same time, Sphinx of the Revelation's triggered ability will trigger twice. This may be relevant if you control a permanent with an ability that triggers \"Whenever you get one or more {E}.\"")
        ruling("2024-06-07", "Some triggered abilities that state that you \"may pay\" a certain amount of {E} describe an effect that happens \"If you do.\" In that case, no player may take actions to try to stop the ability's effect after you make your choice. If the payment is followed by the phrase \"When you do,\" then you'll choose any targets for that reflexive triggered ability and put it on the stack before players can take actions.")
        ruling("2024-06-07", "If an effect says you get one or more {E}, you get that many energy counters. To pay one or more {E}, you lose that many energy counters. You can't pay more energy counters than you have. Any effects that interact with counters a player gets, has, or loses can interact with energy counters.")
        ruling("2024-06-07", "{E} is the energy symbol. It represents one energy counter.")
    }
}
