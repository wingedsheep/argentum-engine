package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val PretendersClaim = card("Pretender's Claim") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Whenever enchanted creature becomes blocked, tap all lands defending player controls."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.becomesBlocked()
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Land.targetPlayerControls(EffectTarget.PlayerRef(Player.DefendingPlayer))),
            Effects.Tap(EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "151"
        artist = "Greg Hildebrandt & Tim Hildebrandt"
        flavorText = "The surest way to lose your holdings is to plead for them in Mercadia City's courts."
        imageUri = "https://cards.scryfall.io/normal/front/2/c/2cc29dab-9211-46bc-a98c-a5dbd5b0980a.jpg?1783945949"
    }
}
