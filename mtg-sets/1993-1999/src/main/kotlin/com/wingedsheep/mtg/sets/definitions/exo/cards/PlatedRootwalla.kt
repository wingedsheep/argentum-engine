package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PlatedRootwalla = card("Plated Rootwalla") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Lizard"
    power = 3
    toughness = 3
    oracleText = "{2}{G}: This creature gets +3/+3 until end of turn. Activate only once each turn."

    activatedAbility {
        cost = Costs.Mana("{2}{G}")
        effect = Effects.ModifyStats(3, 3, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.OncePerTurn)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "116"
        artist = "Randy Elliott"
        flavorText = "\" . . . And the third little boar built his house out of rootwalla plates . . . .\"\n—Skyshroud children's story"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4bf4da70-c656-4e40-bb0f-68e9dda024c9.jpg?1783946504"
        ruling("2006-02-01", "If this card's ability is activated by one player, then another player takes control of it on the same turn, the second player can't activate its ability that turn.")
    }
}
