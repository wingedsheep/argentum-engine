package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Stern Judge — Torment #16
 * {2}{W} · Creature — Human Cleric · 2/2
 *
 * {T}: Each player loses 1 life for each Swamp they control.
 *
 * [Effects.ForEachPlayer] rebinds "you" to the visited player, so `landsWithSubtype` counts that
 * player's own Swamps and [EffectTarget.Controller] is that player.
 */
val SternJudge = card("Stern Judge") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 2
    toughness = 2
    oracleText = "{T}: Each player loses 1 life for each Swamp they control."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.ForEachPlayer(
            Player.Each,
            Effects.LoseLife(DynamicAmounts.landsWithSubtype(Subtype.SWAMP), EffectTarget.Controller),
        )
        description = "{T}: Each player loses 1 life for each Swamp they control."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "16"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/4/3/436044d7-981c-4273-a0b4-6dd455608c47.jpg?1783945168"
    }
}
