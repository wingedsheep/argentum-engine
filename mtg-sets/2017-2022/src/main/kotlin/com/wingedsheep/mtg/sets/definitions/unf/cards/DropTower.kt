package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.AttractionFace
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DropTower = card("Drop Tower") {
    colorIdentity = ""
    typeLine = "Artifact — Attraction"
    oracleText = "Visit — Target creature gains flying until end of turn, or until any player rolls a 1, whichever comes first."

    triggeredAbility {
        trigger = Triggers.you.visitsThisAttraction()
        effect = Effects.GrantKeyword(
            Keyword.FLYING, target(TargetFilter.Creature), Duration.EndOfTurnOrDieResult(1)
        )
    }

    metadata {
        attractionFaces = mapOf(
            "209a" to AttractionFace(setOf(2, 3, 6), "https://cards.scryfall.io/normal/front/b/7/b738cd8d-f88b-431e-b66f-dc32e39a9606.jpg?1783920511"),
            "209b" to AttractionFace(setOf(2, 4, 6), "https://cards.scryfall.io/normal/front/0/1/019e070e-bc22-416a-a424-2ac285704b8f.jpg?1783920511"),
            "209c" to AttractionFace(setOf(2, 5, 6), "https://cards.scryfall.io/normal/front/9/9/99613047-706f-450d-90bf-d66a11293ec6.jpg?1783920510"),
            "209d" to AttractionFace(setOf(3, 4, 6), "https://cards.scryfall.io/normal/front/4/5/4573d1a0-f4b0-43f2-a7fb-8af6b1c4ecde.jpg?1783920510"),
            "209e" to AttractionFace(setOf(3, 5, 6), "https://cards.scryfall.io/normal/front/4/7/47cb926f-22c1-450b-82cd-bb3c861b80a3.jpg?1783920510"),
            "209f" to AttractionFace(setOf(4, 5, 6), "https://cards.scryfall.io/normal/front/c/c/cc0aedb2-de98-4abc-9d4e-7f682ee9a26b.jpg?1783920510"),
        )
        rarity = Rarity.COMMON
        collectorNumber = "209a"
        artist = "Dmitry Burmak"
        flavorText = "\"I can see the next star system from here!\""
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b738cd8d-f88b-431e-b66f-dc32e39a9606.jpg?1783920511"
        ruling("2022-10-07", "You can choose Drop Tower’s effect for Grand Marshal Macie’s last ability. If you do, the effect won’t end even if a player rolls a 1, though if that happens, the effect will end as soon as Grand Marshal Macie untaps.")
        ruling("2022-10-07", "As soon as a player rolls a 1, the creature will no longer be granted flying from Drop Tower. No player may take any actions between the result of die roll coming up 1 and the flying effect ending.")
    }
}
