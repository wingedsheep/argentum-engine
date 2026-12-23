package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GrantCantLoseGameFromLife
import com.wingedsheep.sdk.scripting.ReplaceDamageWith
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SoulEcho = card("Soul Echo") {
    manaCost = "{X}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "This enchantment enters with X echo counters on it.\n" +
        "You don't lose the game for having 0 or less life.\n" +
        "At the beginning of your upkeep, sacrifice this enchantment if there are no echo counters on it. " +
        "Otherwise, target opponent may choose that for each 1 damage that would be dealt to you until " +
        "your next upkeep, you remove an echo counter from this enchantment instead."

    replacementEffect(EntersWithDynamicCounters(counterType = CounterType.ECHO, count = DynamicAmounts.castX()))

    staticAbility {
        ability = GrantCantLoseGameFromLife
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val opponent = target(Targets.Opponent)
        effect = Effects.If(
            condition = Conditions.SourceCounterCountAtLeast(CounterType.ECHO, 1),
            then = Effects.May(
                decisionMaker = opponent,
                prompt = "Replace damage to this enchantment's controller with removing echo counters until their next upkeep?",
                effect = Effects.GrantReplacementEffect(
                    replacement = ReplaceDamageWith(
                        Effects.RemoveCounters(CounterType.ECHO, DynamicAmounts.wouldBeDamage(), EffectTarget.Self),
                        appliesTo = EventPattern.DamageEvent(recipient = Recipient.You)
                    ),
                    duration = Duration.UntilYourNextUpkeep
                )
            ),
            otherwise = Effects.SacrificeTarget(EffectTarget.Self)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cb6f9427-ef5c-49fd-81e1-ddf130d69da0.jpg?1783947116"
        ruling("2004-10-04", "If you take damage between the start of the upkeep step and the time in which the upkeep trigger resolves, then Soul Echo will not affect that damage and you will be affected by the damage as normal.")
        ruling("2004-10-04", "If you have more than one Soul Echo, the opponent chooses which ones will be replacing damage that turn (if any). And when damage happens, you decide which one of the ones the opponent selected that you want the damage to be replaced with, but the damage all goes to one of them.")
        ruling("2004-10-04", "If this card runs out of counters before your next upkeep, the effect still replaces the damage and uselessly tries to remove counters from the now empty card.")
        ruling("2004-10-04", "In a multi-player game, you choose a new opponent during each of your upkeeps.")
    }
}
