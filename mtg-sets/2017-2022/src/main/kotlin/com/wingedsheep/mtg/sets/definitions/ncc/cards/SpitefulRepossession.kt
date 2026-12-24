package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SpitefulRepossession = card("Spiteful Repossession") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Spiteful Repossession deals damage to each opponent who controls more lands than you equal to the " +
        "difference. Then create a number of Treasure tokens equal to the damage dealt this way."

    spell {
        effect = Effects.Pipeline {
            val lands = storeNumber(DynamicAmounts.landsYouControl())
            val dealt = collectFrom(Player.EachOpponent) {
                val difference = DynamicAmounts.nonNegative(DynamicAmounts.landsYouControl() - lands.amount)
                val actual = runStoringNumber { Effects.DealDamage(difference, EffectTarget.Controller, damageDealtVariable = it) }
                storePlayer(times = actual.amount)
            }
            run(Effects.CreateTreasure(dealt.count))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "90"
        artist = "Stanton Feng"
        flavorText = "Late payment shall be extracted however they see fit."
        imageUri = "https://cards.scryfall.io/normal/front/3/5/354790c1-ce19-4ed5-9cef-f2e2ee621578.jpg?1783923341"
    }
}
