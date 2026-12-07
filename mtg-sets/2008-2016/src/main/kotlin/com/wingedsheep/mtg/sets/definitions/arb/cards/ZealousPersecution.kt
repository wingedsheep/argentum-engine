package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Zealous Persecution — Alara Reborn #85
 * {W}{B} · Instant
 *
 * Until end of turn, creatures you control get +1/+1 and creatures your opponents control get -1/-1.
 *
 * Canonical printing: Alara Reborn, the card's first printing.
 *
 * Two [Effects.ForEachInGroup] sweeps — a pump over your creatures, then Minister of Pain's
 * -1/-1 over the opponents' — so the affected sets are locked in as the spell resolves.
 */
val ZealousPersecution = card("Zealous Persecution") {
    manaCost = "{W}{B}"
    colorIdentity = "WB"
    typeLine = "Instant"
    oracleText = "Until end of turn, creatures you control get +1/+1 and creatures your opponents control get -1/-1."

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreaturesYouControl,
            Effects.ModifyStats(1, 1, EffectTarget.IterationEntity),
        ) then Effects.ForEachInGroup(
            GroupFilter.AllCreaturesOpponentsControl,
            Effects.ModifyStats(-1, -1, EffectTarget.IterationEntity),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "85"
        artist = "Christopher Moeller"
        flavorText = "\"Jharic returned from Grixis changed, a haunted look in her eyes. She destroyed them with an unholy glee that made me shudder.\"\n—Knight-Captain Wyhorn"
        imageUri = "https://cards.scryfall.io/normal/front/0/7/07d8ae46-14ec-4878-ba8a-a47d4508c6d7.jpg"
    }
}
