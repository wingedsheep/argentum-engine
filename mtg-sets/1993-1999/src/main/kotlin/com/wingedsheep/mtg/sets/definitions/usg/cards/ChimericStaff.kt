package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Chimeric Staff — Urza's Saga #288
 * {4} · Artifact
 *
 * {X}: This artifact becomes an X/X Construct artifact creature until end of turn.
 *
 * The X/X base P/T is locked in on resolution off the activation's chosen X (Lair of the Hydra's
 * shape of [Effects.BecomeCreature]). It stays an artifact, so only the Construct subtype is set.
 * X = 0 is legal: the staff becomes a 0/0 and is put into the graveyard by state-based actions.
 */
val ChimericStaff = card("Chimeric Staff") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{X}: This artifact becomes an X/X Construct artifact creature until end of turn."

    activatedAbility {
        cost = Costs.Mana("{X}")
        effect = Effects.BecomeCreature(
            target = EffectTarget.Self,
            power = DynamicAmounts.xValue(),
            toughness = DynamicAmounts.xValue(),
            creatureTypes = setOf("Construct"),
            duration = Duration.EndOfTurn,
        )
        description = "{X}: This artifact becomes an X/X Construct artifact creature until end of turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "288"
        artist = "Michael Sutfin"
        flavorText = "A snake in the grasp."
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a27c228b-8339-49d1-af0c-05e7d7ba4c9d.jpg?1783946307"
    }
}
