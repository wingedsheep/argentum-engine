package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EldritchImmunity = card("Eldritch Immunity") {
    manaCost = "{C}"
    colorIdentity = ""
    typeLine = "Kindred Instant — Eldrazi"
    oracleText = "Target creature you control gains protection from each color until end of turn.\n" +
        "Overload {4}{C} (You may cast this spell for its overload cost. If you do, change \"target\" in its " +
        "text to \"each.\")"

    keywordAbility(KeywordAbility.overload("{4}{C}"))

    spell {
        val t = target(TargetFilter.CreatureYouControl)
        fun protection(creature: EffectTarget) = Effects.Composite(
            Color.entries.map { color -> Effects.GrantProtectionFromColor(color, creature) }
        )
        effect = protection(t)
        overloadEffect = Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl, protection(EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "33"
        artist = "Carlos Palma Cruchaga"
        flavorText = "The hail of arrows flew straight and true. But as the arrows got close, they simply ceased to be."
        imageUri = "https://cards.scryfall.io/normal/front/6/4/64a63b90-dbd6-4b66-8031-a3e230ada5b9.jpg?1783911428"
        ruling("2024-06-07", "Overload doesn't change when you can cast the spell.")
        ruling("2024-06-07", "If you don't pay the overload cost of a spell, that spell will have a single target. If you pay the overload cost, the spell won't have any targets.")
        ruling("2024-06-07", "Kindred is a card type that allows noncreature cards to have creature types. For example, Echoes of Eternity is an Eldrazi (although not a creature) while on the battlefield and an Eldrazi card (although not a creature card) in zones other than the battlefield.")
        ruling("2024-06-07", "While it appears only on cards that already have other card types, kindred is a card type and will be counted by effects that refer to the number of card types among cards in a zone.")
        ruling("2024-06-07", "If you are instructed to cast a spell with overload \"without paying its mana cost,\" you can't choose to pay its overload cost instead.")
        ruling("2024-06-07", "Effects that cause you to pay more or less for a spell will cause you to pay that much more or less while casting it for its overload cost, too.")
        ruling("2024-06-07", "Because a spell with overload doesn't target when its overload cost is paid, it may affect permanents with hexproof or with protection from the appropriate color.")
        ruling("2024-06-07", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying (such as an overload cost), add any cost increases, then apply any cost reductions. The mana value of the spell is determined by only its mana cost, no matter what the total cost to cast that spell was.")
    }
}
