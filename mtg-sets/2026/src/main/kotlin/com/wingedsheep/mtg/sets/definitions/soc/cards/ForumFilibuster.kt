package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ForumFilibuster = card("Forum Filibuster") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, create a 2/1 white and black Inkling creature token with flying. " +
        "When you do, return up to one target Aura or Equipment card from your graveyard to the " +
        "battlefield attached to that token."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.ReflexiveTrigger(
            action = Effects.CreateToken(
                power = 2, toughness = 1,
                colors = setOf(Color.WHITE, Color.BLACK),
                creatureTypes = setOf("Inkling"),
                keywords = setOf(Keyword.FLYING),
                imageUri = "https://cards.scryfall.io/normal/front/b/2/b2ef67fc-b544-4fb3-8362-a29d4533fdd7.jpg?1783903569"
            ),
            optional = false
        ) {
            val attachment = target(
                TargetFilter(
                    (GameObjectFilter.Enchantment.withSubtype("Aura") or GameObjectFilter.Artifact.withSubtype("Equipment")).ownedByYou(),
                    zone = Zone.GRAVEYARD
                ),
                optional = true
            )
            effect = Effects.Pipeline {
                move(
                    gather(CardSource.Entity(attachment)),
                    CardDestination.ToZone(Zone.BATTLEFIELD),
                    attachTo = CollectionSlot.CreatedTokens.asTarget
                )
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Inkognit"
        flavorText = "\"If they will not listen to reason, drown them in nonsense.\"\n—Embrose, dean of shadow"
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c2fcf3e-63ce-45bd-afc4-2c11f54c70c4.jpg?1783903863"
        ruling("2026-03-20", "You don't choose a target for Forum Filibuster's ability at the time it triggers. Instead, a second \"reflexive\" ability triggers whenever you create the specified token this way. You choose a target for that ability as it goes on the stack. Each player may respond to that triggered ability as normal.")
    }
}
