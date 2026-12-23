package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SamiteAlchemist = card("Samite Alchemist") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 0
    toughness = 2
    oracleText = "{W}{W}, {T}: Prevent the next 4 damage that would be dealt this turn to target creature you " +
        "control. Tap that creature. It doesn't untap during your next untap step."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}{W}"), Costs.Tap)
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.PreventNextDamage(4, creature) then
            Effects.Tap(creature) then
            Effects.SkipUntap(
                target = EffectTarget.Controller,
                permanents = GameObjectFilter.Any.withStatePredicate(StatePredicate.IsEntity(creature)),
                lockedAtResolution = true
            )
        description = "{W}{W}, {T}: Prevent the next 4 damage that would be dealt this turn to target creature you control. " +
            "Tap that creature. It doesn't untap during your next untap step."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "13a"
        artist = "Tom Wänerstrand"
        flavorText = "\"Powders and potions are nothing compared to faith.\"\n—Baris, Serra Inquisitor"
        imageUri = "https://cards.scryfall.io/normal/front/6/8/68224871-d4c2-4b43-9ab8-c0685588b035.jpg?1783947301"
    }
}
