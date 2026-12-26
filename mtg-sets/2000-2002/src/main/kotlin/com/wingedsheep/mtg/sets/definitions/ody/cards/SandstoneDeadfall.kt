package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SandstoneDeadfall = card("Sandstone Deadfall") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}, Sacrifice two lands and this artifact: Destroy target attacking creature."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeMultiple(2, GameObjectFilter.Land), Costs.SacrificeSelf)
        val t = target(TargetFilter.AttackingCreature)
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "307"
        artist = "Jim Nelson"
        flavorText = "\"Two or three tons of rock can really get you down—and keep you there.\"\n—Kamahl, pit fighter"
        imageUri = "https://cards.scryfall.io/normal/front/2/4/241ebc17-b8ae-4ca4-8413-f53501d86244.jpg?1783945202"
    }
}
