package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GhorClanBloodscale = card("Ghor-Clan Bloodscale") {
    manaCost = "{3}{R}"
    colorIdentity = "RG"
    typeLine = "Creature — Lizard Warrior"
    power = 2
    toughness = 1
    oracleText = "First strike\n" +
        "{3}{G}: This creature gets +2/+2 until end of turn. Activate only once each turn."

    keywords(Keyword.FIRST_STRIKE)

    activatedAbility {
        cost = Costs.Mana("{3}{G}")
        effect = Effects.ModifyStats(2, 2, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.OncePerTurn)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "66"
        artist = "Paolo Parente"
        flavorText = "At mealtimes, the Gruul customarily omit such niceties as using forks or killing the entrée."
        imageUri = "https://cards.scryfall.io/normal/front/0/0/00cab68b-ee26-46eb-a18b-9b42bf2d10e5.jpg"
        ruling("2006-02-01", "If this card's ability is activated by one player, then another player takes control of it on the same turn, the second player can't activate its ability that turn.")
    }
}
