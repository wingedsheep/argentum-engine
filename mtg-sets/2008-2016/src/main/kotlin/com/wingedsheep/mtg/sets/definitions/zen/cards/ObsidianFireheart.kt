package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Obsidian Fireheart
 * {1}{R}{R}{R}
 * Creature — Elemental
 * 4/4
 *
 * {1}{R}{R}: Put a blaze counter on target land without a blaze counter on it. For as long as that
 * land has a blaze counter on it, it has "At the beginning of your upkeep, this land deals 1 damage
 * to you." (The land continues to burn after this creature has left the battlefield.)
 *
 * The grant is keyed to the counter, not to the Fireheart: [Duration.WhileAffectedHasCounter]
 * captures the land itself at resolution, so it outlives the Fireheart (ruling), ends once the
 * blaze counters are gone, and never follows a counter moved to another land (ruling). The granted
 * trigger's "your" is the land's controller (the granted ability's controller), and
 * [EffectTarget.Controller] is that same player, so whoever controls the land when it triggers
 * takes the damage (ruling). Extra blaze counters change nothing — it's still one trigger.
 */
val ObsidianFireheart = card("Obsidian Fireheart") {
    manaCost = "{1}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 4
    toughness = 4
    oracleText = "{1}{R}{R}: Put a blaze counter on target land without a blaze counter on it. For as " +
        "long as that land has a blaze counter on it, it has \"At the beginning of your upkeep, this " +
        "land deals 1 damage to you.\" (The land continues to burn after this creature has left the " +
        "battlefield.)"

    activatedAbility {
        cost = Costs.Mana("{1}{R}{R}")
        val land = target(TargetFilter(GameObjectFilter.Land.withoutCounter(CounterType.BLAZE)))
        effect = Effects.AddCounters(CounterType.BLAZE, 1, land) then
            Effects.GrantTriggeredAbility(
                ability = TriggeredAbility.create(
                    trigger = Triggers.you.beginningOf(Step.UPKEEP),
                    effect = Effects.DealDamage(1, EffectTarget.Controller),
                    descriptionOverride = "At the beginning of your upkeep, this land deals 1 damage to you."
                ),
                target = land,
                duration = Duration.WhileAffectedHasCounter(CounterType.BLAZE)
            )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "140"
        artist = "Raymond Swanland"
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1fbf7e23-5610-45d7-a273-923433d10934.jpg?1783942141"
        ruling(
            "2009-10-01",
            "As the reminder text indicates, whether the targeted land has the triggered ability that's been granted to it depends only on whether it has a blaze counter on it, not on whether Obsidian Fireheart is still on the battlefield.",
        )
        ruling(
            "2009-10-01",
            "The ability gained by the land triggers at the beginning of the upkeep of the land's controller, not the beginning of the upkeep of Obsidian Fireheart's controller. The player who controls the land at the time the ability triggers is the one who's dealt damage.",
        )
        ruling(
            "2009-10-01",
            "If all blaze counters on a land are moved to a different land, the triggered ability doesn't follow them. The first land no longer has the ability because it no longer has a blaze counter on it. The second land doesn't have the ability because Obsidian Fireheart didn't target it.",
        )
    }
}
