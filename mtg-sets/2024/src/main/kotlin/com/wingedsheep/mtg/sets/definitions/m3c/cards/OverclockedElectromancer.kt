package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OverclockedElectromancer = card("Overclocked Electromancer") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lizard Wizard"
    power = 2
    toughness = 2
    oracleText = "At the beginning of combat on your turn, you may pay {E}{E}{E}. If you do, put a +1/+1 counter on " +
        "this creature.\n" +
        "Whenever this creature attacks, double its power until end of turn.\n" +
        "Whenever this creature deals combat damage to a creature, if that creature was dealt excess " +
        "damage this turn, you get X {E}, where X is that excess damage."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.MayPay(Effects.PayExactCounters(CounterType.ENERGY, 3), Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self))
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ModifyStats(DynamicAmounts.sourcePower(), DynamicAmounts.fixed(0), EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyCreature)
        interveningIf = Conditions.CompareAmounts(DynamicAmounts.triggerExcessDamageAmount(), ComparisonOperator.GTE, 1)
        effect = Effects.AddDynamicCounters(CounterType.ENERGY, DynamicAmounts.triggerExcessDamageAmount(), EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "58"
        artist = "Brent Hollowell"
        imageUri = "https://cards.scryfall.io/normal/front/2/6/2670583a-bbd9-4e99-86d9-97e06227dc2a.jpg?1783911421"
        ruling("2024-06-07", "{E} is the energy symbol. It represents one energy counter.")
        ruling("2024-06-07", "To double Overclocked Electromancer's power, it gets +X/+0, where X is its power when its second ability resolves.")
        ruling("2024-06-07", "Keep track of how many energy counters each player has. Potential ways to track this include writing theme down on paper or using dice, but any method that is clear and mutually agreeable is fine. (At higher levels of tournament play, dice may not be allowed for tracking counters that players have.)")
        ruling("2024-06-07", "Some triggered abilities state that you \"may pay\" a certain amount of {E}. You can't pay that amount multiple times to multiply the effect. You simply choose whether or not to pay that amount of {E} as the ability resolves.")
        ruling("2024-06-07", "Some triggered abilities that state that you \"may pay\" a certain amount of {E} describe an effect that happens \"If you do.\" In that case, no player may take actions to try to stop the ability's effect after you make your choice. If the payment is followed by the phrase \"When you do,\" then you'll choose any targets for that reflexive triggered ability and put it on the stack before players can take actions.")
        ruling("2024-06-07", "Some spells and abilities that give you {E} may require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won't resolve. You won't get any {E}.")
        ruling("2024-06-07", "Energy counters aren't mana. They don't go away as steps, phases, and turns end, and effects that add mana \"of any type\" can't give you energy counters.")
        ruling("2024-06-07", "If an effect says you get one or more {E}, you get that many energy counters. To pay one or more {E}, you lose that many energy counters. You can't pay more energy counters than you have. Any effects that interact with counters a player gets, has, or loses can interact with energy counters.")
        ruling("2024-06-07", "Energy counters are a kind of counter that a player may have. They're not associated with any specific permanents.")
        ruling("2024-06-07", "Excess damage has been dealt to a creature if the damage dealt to it is greater than lethal damage. Usually, this means damage greater than its toughness, although damage already marked on the creature is taken into account.")
        ruling("2024-06-07", "If a spell or ability with one or more targets states that you \"may pay\" some amount of {E}, and each permanent that it targets has become an illegal target, the spell or ability won't resolve. You can't pay any {E} even if you want to.")
    }
}
