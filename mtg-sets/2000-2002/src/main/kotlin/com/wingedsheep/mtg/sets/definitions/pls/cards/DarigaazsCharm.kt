package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DarigaazsCharm = card("Darigaaz's Charm") {
    manaCost = "{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Return target creature card from your graveyard to your hand.\n" +
        "• Darigaaz's Charm deals 3 damage to any target.\n" +
        "• Target creature gets +3/+3 until end of turn."

    spell {
        modal(chooseCount = 1) {
            mode("Return target creature card from your graveyard to your hand") {
                val t = target(TargetFilter.CreatureInYourGraveyard)
                effect = Effects.ReturnToHandFromGraveyard(t)
            }
            mode("Darigaaz's Charm deals 3 damage to any target") {
                val t = target(Targets.Any)
                effect = Effects.DealDamage(3, t)
            }
            mode("Target creature gets +3/+3 until end of turn") {
                val t = target(TargetFilter.Creature)
                effect = Effects.ModifyStats(3, 3, t)
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "100"
        artist = "David Martin"
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cf4c9d6a-86eb-45be-9405-473eb263b94c.jpg?1783945608"
    }
}
