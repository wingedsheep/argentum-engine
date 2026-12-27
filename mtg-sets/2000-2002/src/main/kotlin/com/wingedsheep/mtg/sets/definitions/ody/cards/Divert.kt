package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Divert = card("Divert") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Change the target of target spell with a single target unless that spell's controller pays {2}."

    spell {
        val t = target(TargetFilter.SpellOnStack.withSingleTarget())
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{2}"),
            player = EffectTarget.PlayerRef(Player.ControllerOf("target spell")),
            suffer = Effects.ChangeTarget()
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "82"
        artist = "Christopher Moeller"
        flavorText = "\"What's the fun of being a wizard if you can't mess with people's heads?\""
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8eb6e9f8-a508-451e-8a72-5f9834ba5352.jpg?1783945261"
    }
}
