package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Legacy Weapon — Apocalypse #137 (canonical printing; reprinted in Tenth Edition #330).
 * {7} · Legendary Artifact
 *
 * {W}{U}{B}{R}{G}: Exile target permanent.
 * If Legacy Weapon would be put into a graveyard from anywhere, reveal Legacy Weapon and shuffle
 * it into its owner's library instead.
 *
 * The shuffle-back is the same card-intrinsic self zone-change replacement as Darksteel Colossus
 * (`selfOnly = true`), so it applies in every zone, not only on the battlefield.
 */
val LegacyWeapon = card("Legacy Weapon") {
    manaCost = "{7}"
    colorIdentity = "WUBRG"
    typeLine = "Legendary Artifact"
    oracleText = "{W}{U}{B}{R}{G}: Exile target permanent.\n" +
        "If Legacy Weapon would be put into a graveyard from anywhere, reveal Legacy Weapon " +
        "and shuffle it into its owner's library instead."

    activatedAbility {
        cost = Costs.Mana("{W}{U}{B}{R}{G}")
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.Exile(permanent)
        description = "{W}{U}{B}{R}{G}: Exile target permanent."
    }

    replacementEffect(
        RedirectZoneChange(
            newDestination = Zone.LIBRARY,
            appliesTo = EventPattern.ZoneChangeEvent(to = Zone.GRAVEYARD),
            selfOnly = true,
            placement = ZonePlacement.Shuffled,
            reveal = true,
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "137"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/3/8/385d8691-b9bd-4b4d-86db-7a7cc6181104.jpg"
    }
}
