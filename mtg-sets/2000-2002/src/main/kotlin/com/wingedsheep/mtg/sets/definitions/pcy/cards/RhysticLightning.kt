package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RhysticLightning = card("Rhystic Lightning") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Rhystic Lightning deals 4 damage to any target unless that permanent's controller or that player " +
        "pays {2}. If they do, Rhystic Lightning deals 2 damage to the permanent or player."

    spell {
        val t = target(Targets.Any)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{2}"),
            suffer = Effects.DealDamage(4, t),
            player = EffectTarget.PlayerRef(Player.ControllerOf("the target", t)),
            onPaid = Effects.DealDamage(2, t)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "99"
        artist = "Roger Raupp"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/21ce365e-3002-42e9-aeb5-1b845408271e.jpg?1783945777"
        ruling("2004-10-04", "The player gets the option to pay when this spell resolves.")
    }
}
