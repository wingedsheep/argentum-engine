package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Reap = card("Reap") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Return up to X target cards from your graveyard to your hand, where X is the number of black " +
        "permanents target opponent controls as you cast this spell."

    spell {
        val opponent = target(Targets.Opponent)
        val limit = DynamicAmounts.battlefield(opponent.asPlayer, GameObjectFilter.Permanent.withColor(Color.BLACK)).count()
        val cards = targets(
            filter = TargetFilter(GameObjectFilter.Any.ownedByYou(), zone = Zone.GRAVEYARD),
            optional = true,
            dynamicMaxCount = limit
        )
        effect = Effects.ForEachTargetOf(cards, Effects.Move(EffectTarget.IterationEntity, Zone.HAND))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "247"
        artist = "Ron Chironna"
        flavorText = "\"Let Volrath choke on his crop of hatred.\"\n—Eladamri, Lord of Leaves"
        imageUri = "https://cards.scryfall.io/normal/front/2/2/229f8a3d-d1a5-46d7-9b1b-e165397e6579.jpg?1783946613"
        ruling("2008-04-01", "This card has received errata so that it now targets a specific opponent.")
        ruling("2008-04-01", "The count of the number of black permanents the targeted opponent controls is done during announcement since it only affects target selection. It does not get recounted later.")
    }
}
