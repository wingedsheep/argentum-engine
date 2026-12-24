package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AuroraShifter = card("Aurora Shifter") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Shapeshifter"
    power = 1
    toughness = 3
    oracleText = "Whenever this creature deals combat damage to a player, you get that many {E}.\n" +
        "At the beginning of combat on your turn, you may pay {E}{E}. When you do, this creature becomes a " +
        "copy of another target creature you control, except it has this ability and \"Whenever this " +
        "creature deals combat damage to a player, you get that many {E}.\""

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.AddDynamicCounters(CounterType.ENERGY, DynamicAmounts.triggerDamageAmount(), EffectTarget.Controller)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.ReflexiveTrigger(action = Effects.PayExactCounters(CounterType.ENERGY, 2)) {
            val creature = target(TargetFilter.OtherCreatureYouControl)
            effect = Effects.EachPermanentBecomesCopyOfTarget(
                target = creature,
                affected = EffectTarget.Self,
                exceptions = CopyExceptions(
                    retainResolvingTriggeredAbility = true,
                    addedTriggeredAbilities = listOf(grantedTriggeredAbility {
                        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
                        effect = Effects.AddDynamicCounters(CounterType.ENERGY, DynamicAmounts.triggerDamageAmount(), EffectTarget.Controller)
                    }),
                ),
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "45"
        artist = "Justyna Dura"
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d76fd397-64ea-4dca-b901-86ce101cb70e.jpg?1783911426"
        ruling("2024-06-07", "If a spell or ability with one or more targets states that you \"may pay\" some amount of {E}, and each permanent that it targets has become an illegal target, the spell or ability won't resolve. You can't pay any {E} even if you want to.")
        ruling("2024-06-07", "Some spells and abilities that give you {E} may require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won't resolve. You won't get any {E}.")
        ruling("2024-06-07", "If the copied creature is copying something else, then Aurora Shifter becomes a copy of whatever that creature copied (with the listed exception).")
        ruling("2024-06-07", "Energy counters are a kind of counter that a player may have. They're not associated with any specific permanents.")
        ruling("2024-06-07", "If the copied creature has {X} in its mana cost, X is 0.")
        ruling("2024-06-07", "Keep track of how many energy counters each player has. Potential ways to track this include writing theme down on paper or using dice, but any method that is clear and mutually agreeable is fine. (At higher levels of tournament play, dice may not be allowed for tracking counters that players have.)")
        ruling("2024-06-07", "Some triggered abilities that state that you \"may pay\" a certain amount of {E} describe an effect that happens \"If you do.\" In that case, no player may take actions to try to stop the ability's effect after you make your choice. If the payment is followed by the phrase \"When you do,\" then you'll choose any targets for that reflexive triggered ability and put it on the stack before players can take actions.")
        ruling("2024-06-07", "Energy counters aren't mana. They don't go away as steps, phases, and turns end, and effects that add mana \"of any type\" can't give you energy counters.")
        ruling("2024-06-07", "Because Aurora Shifter isn't entering the battlefield when it becomes a copy of another creature, any \"When [this creature] enters the battlefield\" or \"[This creature] enters the battlefield with\" abilities of the copied creature won't apply.")
        ruling("2024-06-07", "{E} is the energy symbol. It represents one energy counter.")
        ruling("2024-06-07", "You don't choose a target for Aurora Shifter's last ability at the time it triggers. Rather, a second \"reflexive\" ability triggers when you pay {E}{E} this way. You choose a target for that ability as it goes on the stack. Each player may respond to this triggered ability as normal.")
        ruling("2024-06-07", "Aurora Shifter copies exactly what was printed on the original creature and nothing else, with the listed exception (unless that permanent is copying something else; see below). It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, and so on.")
        ruling("2024-06-07", "If an effect says you get one or more {E}, you get that many energy counters. To pay one or more {E}, you lose that many energy counters. You can't pay more energy counters than you have. Any effects that interact with counters a player gets, has, or loses can interact with energy counters.")
        ruling("2024-06-07", "Some triggered abilities state that you \"may pay\" a certain amount of {E}. You can't pay that amount multiple times to multiply the effect. You simply choose whether or not to pay that amount of {E} as the ability resolves.")
    }
}
