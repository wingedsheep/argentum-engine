package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SurgeToVictory = card("Surge to Victory") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Exile target instant or sorcery card from your graveyard. Creatures you control get +X/+0 until " +
        "end of turn, where X is that card's mana value. Whenever a creature you control deals combat " +
        "damage to a player this turn, copy the exiled card. You may cast the copy without paying its mana " +
        "cost."

    spell {
        target(TargetFilter.InstantOrSorceryInYourGraveyard)
        effect = Effects.Pipeline {
            val exiled = moveTracked(gather(CardSource.ChosenTargets), CardDestination.ToZone(Zone.EXILE))
            run(Effects.ForEachInGroup(
                GroupFilter.AllCreaturesYouControl,
                Effects.ModifyStats(DynamicAmounts.manaValueOf(exiled), DynamicAmounts.fixed(0), EffectTarget.IterationEntity),
            ))
            run(Effects.CreateDelayedTrigger(
                trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dealsCombatDamage(Recipient.AnyPlayer),
                carry = listOf(exiled),
                effect = Effects.Pipeline {
                    val copy = copyCard(exiled.asTarget)
                    castOneForFree(copy)
                },
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "58"
        artist = "Grzegorz Rutkowski"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0f02698f-d954-42e0-b4d6-9daf65f29e36.jpg?1783927590"
        ruling("2021-04-16", "If the spell you cast has {X} in its mana cost, you must choose 0 as the value of X.")
        ruling("2021-04-16", "You cast the copies while the delayed triggered ability of Surge to Victory is resolving. Ignore any timing restrictions based on the copies' card types.")
        ruling("2021-04-16", "Copying the card doesn't cause magecraft abilities to trigger, although casting the copies does.")
        ruling("2021-04-16", "If you cast a spell \"without paying its mana cost,\" you can't pay any alternative costs. You can, however, pay additional costs, such as kicker costs. If the card has any mandatory additional costs, you must pay those.")
    }
}
