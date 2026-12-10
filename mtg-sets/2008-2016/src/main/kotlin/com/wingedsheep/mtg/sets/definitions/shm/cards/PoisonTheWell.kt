package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Poison the Well — Shadowmoor #193
 * {2}{B/R}{B/R} · Sorcery
 * Destroy target land. Poison the Well deals 2 damage to that land's controller.
 *
 * Destroy first, then 2 damage to the land's controller (last-known controller once it's gone).
 * The damage is dealt even if the land isn't destroyed (indestructible, regeneration). An
 * illegal target on resolution fizzles the whole spell — no damage.
 */
val PoisonTheWell = card("Poison the Well") {
    manaCost = "{2}{B/R}{B/R}"
    colorIdentity = "BR"
    typeLine = "Sorcery"
    oracleText = "Destroy target land. Poison the Well deals 2 damage to that land's controller."

    spell {
        val land = target(TargetFilter.Land)
        // Oracle order: destroy, then damage "that land's controller" — read off last-known
        // information when the land is gone (CR 608.2h), its live controller when it survived.
        effect = Effects.Destroy(land) then
            Effects.DealDamage(2, EffectTarget.PlayerRef(Player.ControllerOf("that land's controller", land)))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "193"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "Wells that provide clean, unhaunted water are rare enough to be worth building " +
            "an entire town around."
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cb86eeec-d50f-4823-86bd-35437926a6e4.jpg?1783942725"
    }
}
