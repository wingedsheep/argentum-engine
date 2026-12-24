package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KalamaxTheStormsire = card("Kalamax, the Stormsire") {
    manaCost = "{1}{G}{U}{R}"
    colorIdentity = "URG"
    typeLine = "Legendary Creature — Elemental Dinosaur"
    power = 4
    toughness = 4
    oracleText = "Whenever you cast your first instant spell each turn, if Kalamax is tapped, copy that spell. You " +
        "may choose new targets for the copy.\n" +
        "Whenever you copy an instant spell, put a +1/+1 counter on Kalamax."

    triggeredAbility {
        trigger = Triggers.you.castsNth(1, GameObjectFilter.Instant)
        interveningIf = Conditions.SourceIsTapped
        effect = Effects.CopyTargetSpell(EffectTarget.TriggeringEntity)
    }

    triggeredAbility {
        trigger = Triggers.you.copies(GameObjectFilter.Instant)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "9"
        artist = "Nicholas Gregory"
        flavorText = "Its mood changes with the weather, and vice versa."
        imageUri = "https://cards.scryfall.io/normal/front/f/9/f990cd78-2165-446f-a116-ae55d7a0f00d.jpg?1783931231"
        ruling("2020-04-17", "You can't choose to pay any additional costs for the copy created by Kalamax's first ability. However, effects based on any additional costs that were paid for the original spell are copied as though those same costs were paid for the copy too.")
        ruling("2020-04-17", "If the spell that's copied has damage divided as it was cast, the division can't be changed, although the targets receiving that damage still can. The same is true of spells that distribute counters.")
        ruling("2020-04-17", "Kalamax's first ability considers the entire turn. If you cast an instant spell before Kalamax becomes tapped, its first ability won't trigger when you cast your second.")
        ruling("2020-04-17", "If an effect copies an instant spell multiple times, Kalamax's last ability triggers that many times.")
        ruling("2020-04-17", "A copy is created even if the spell that caused Kalamax's ability to trigger has been countered by the time that ability resolves. The copy resolves before the original spell.")
        ruling("2020-04-17", "An ability that triggers when a player copies a spell resolves before the copy. It resolves even if that spell is countered.")
        ruling("2020-04-17", "If Kalamax becomes tapped as a cost to cast your first instant spell in a turn, its first ability triggers.")
        ruling("2020-04-17", "If an effect copies a card rather than a spell (such as that of God-Eternal Kefnet), this doesn't cause Kalamax's last ability to trigger.")
        ruling("2020-04-17", "The copies that Kalamax's first ability creates are created on the stack, so they're not \"cast.\" Abilities that trigger when a player casts a spell won't trigger.")
        ruling("2020-04-17", "If the spell that's copied is modal (that is, it says \"Choose one —\" or the like), the copy created by Kalamax's first ability will have the same mode or modes. You can't choose different ones.")
    }
}
