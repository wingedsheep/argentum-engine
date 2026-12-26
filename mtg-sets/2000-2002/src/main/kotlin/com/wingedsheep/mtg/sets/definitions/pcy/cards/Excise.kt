package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Excise = card("Excise") {
    manaCost = "{X}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Exile target attacking creature unless its controller pays {X}."

    spell {
        val creature = target(TargetFilter.AttackingCreature)
        val payer = Player.ControllerOf("that creature", creature)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{X}"),
            player = EffectTarget.PlayerRef(payer),
            suffer = Effects.Exile(creature)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "8"
        artist = "Joel Biske"
        flavorText = "\"Creation is no great feat. Anything you make, I can unmake in a heartbeat.\"\n—Alexi, zephyr mage"
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8d4f97dd-434b-4156-8e9d-253a943784e3.jpg?1783945798"
        ruling("2004-10-04", "The creature’s controller gets the option to pay when this spell resolves.")
    }
}
