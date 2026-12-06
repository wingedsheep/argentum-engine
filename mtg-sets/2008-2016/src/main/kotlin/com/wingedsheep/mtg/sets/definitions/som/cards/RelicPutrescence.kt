package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Relic Putrescence — Scars of Mirrodin #77
 * {2}{B} · Enchantment — Aura
 *
 * Enchant artifact
 * Whenever enchanted artifact becomes tapped, its controller gets a poison counter.
 *
 * The Artifact Possession tap trigger with the Virulent Wound poison payoff. "Its controller" is
 * [EffectTarget.ControllerOfTriggeringEntity]: read as the ability resolves, falling back to the
 * artifact's last-known controller if it has left the battlefield — exactly the 2011 ruling.
 */
val RelicPutrescence = card("Relic Putrescence") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant artifact\nWhenever enchanted artifact becomes tapped, its controller gets a poison counter."
    auraTarget = TargetObject(filter = TargetFilter.Artifact)

    triggeredAbility {
        trigger = Triggers.attached.becomesTapped()
        effect = Effects.AddCounters(CounterType.POISON, 1, EffectTarget.ControllerOfTriggeringEntity)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "77"
        artist = "Allen Williams"
        flavorText = "\"Until we shed the curse of sentience, we must endure its grotesque handiwork.\"\n—Vorinclex, Voice of Hunger"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca940b4e-6f5e-4492-b6e0-dbf619eddadd.jpg?1783941728"
        ruling("2011-01-01", "Relic Putrescence may target and may enchant an artifact that's already tapped. It won't do anything until the enchanted artifact changes from being untapped to being tapped.")
        ruling("2011-01-01", "The player who gets the poison counter is the player who, at the time the ability resolves, controls the artifact that became tapped. If that artifact is no longer on the battlefield, its last existence on the battlefield is checked to determine its controller. It doesn't matter whether Relic Putrescence is still on the battlefield as the ability resolves, what artifact it's enchanting at that time, who controlled the artifact at the time it became tapped, or who tapped it.")
        ruling("2011-01-01", "If the enchanted artifact is tapped as a cost to activate a mana ability, the mana ability resolves immediately, then Relic Putrescence's ability goes on the stack.")
    }
}
