package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val BiowasteBlob = card("Biowaste Blob") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ooze"
    power = 0
    toughness = 0
    oracleText = "Oozes you control get +1/+1.\n" +
        "At the beginning of your upkeep, if you control a commander, create a token that's a copy of this " +
        "creature."

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.Creature.withSubtype("Ooze").youControl()))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.YouControl(GameObjectFilter.Permanent.commander())
        effect = Effects.CreateTokenCopyOfSelf()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "219"
        artist = "Simon Dominic"
        flavorText = "\"The Simic will be fined for contaminating the waterways. In the meantime, seize that blob!\"\n—Arrester Polgar"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8bbf476f-ccc8-42ac-8d01-64bb85552acd.jpg?1783928799"
        ruling("2020-11-10", "Biowaste Blob's second ability doesn't trigger if you don't control a commander immediately as your upkeep begins. Players can't choose to take actions during your turn before your upkeep begins. If you don't control a commander when the trigger resolves, it won't create a token. These don't have to be the same commander at both times, however, and it doesn't have to be your commander.")
        ruling("2020-11-10", "Biowaste Blob's first ability affects itself.")
        ruling("2020-11-10", "The token copy won't copy counters or damage marked on Biowaste Blob, nor will it copy other effects that have changed Biowaste Blob's power, toughness, types, color, and so on. Normally, this means the token will simply be a Biowaste Blob, but if any copy effects have affected the original Biowaste Blob, the token will take those into account.")
        ruling("2020-11-10", "If Biowaste Blob leaves the battlefield before its triggered ability resolves, the token will still enter the battlefield as a copy of Biowaste Blob, using Biowaste Blob's copiable values from when it was last on the battlefield.")
        ruling("2020-11-10", "The token copy will have Biowaste Blob's abilities, including the ability to create token copies of itself.")
    }
}
