package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val MuscleBurst = card("Muscle Burst") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target creature gets +X/+X until end of turn, where X is 3 plus the number of cards named Muscle " +
        "Burst in all graveyards."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val matches = GameObjectFilter.Any.namedInGraveyard("Muscle Burst", alsoCounts = "Diligent Farmhand")
            val amount = gather(Zone.GRAVEYARD, Player.Each, matches).count + 3
            run(Effects.ModifyStats(amount, amount, t))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "252"
        artist = "Gary Ruddell"
        flavorText = "As strong as a centaur's will."
        imageUri = "https://cards.scryfall.io/normal/front/2/1/217dada5-7ffc-488b-8062-34c034906ea9.jpg?1783945215"
    }
}
