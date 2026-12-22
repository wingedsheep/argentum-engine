package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Mana Skimmer — Time Spiral #117
 * {3}{B} · Creature — Leech · 2/2 · Common
 *
 * Flying
 * Whenever this creature deals damage to a player, tap target land that player controls. That land
 * doesn't untap during its controller's next untap step.
 *
 * Any damage to any player counts, combat or not, its own controller included. The damaged player
 * is the triggering player, which `controlledByTriggeringPlayer()` reads for "that player
 * controls". The untap lock follows the land, so it waits for the next untap step of whoever
 * controls the land by then.
 */
val ManaSkimmer = card("Mana Skimmer") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Leech"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Whenever this creature deals damage to a player, tap target land that player controls. That land doesn't untap during its controller's next untap step."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.AnyPlayer)
        val land = target(TargetFilter(GameObjectFilter.Land.controlledByTriggeringPlayer()))
        effect = Effects.Tap(land) then
            Effects.GrantKeyword(
                AbilityFlag.DOESNT_UNTAP,
                land,
                Duration.UntilAfterAffectedControllersNextUntap(),
            )
        description = "Whenever this creature deals damage to a player, tap target land that player controls. " +
            "That land doesn't untap during its controller's next untap step."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "117"
        artist = "Daniel Gelon"
        flavorText = "They traverse the mana-starved wastes in search of richer lands."
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8a39ed44-bc0c-40e2-ba53-cd586c2d5877.jpg?1783943231"
    }
}
