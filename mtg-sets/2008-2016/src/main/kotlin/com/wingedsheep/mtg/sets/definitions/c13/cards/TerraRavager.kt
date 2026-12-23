package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TerraRavager = card("Terra Ravager") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Beast"
    power = 0
    toughness = 4
    oracleText = "Whenever this creature attacks, it gets +X/+0 until end of turn, where X is the number of lands " +
        "defending player controls."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ModifyStats(
            power = DynamicAmounts.battlefield(Player.DefendingPlayer, GameObjectFilter.Land).count(),
            toughness = DynamicAmounts.fixed(0),
            target = EffectTarget.Self,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "126"
        artist = "Ralph Horsley"
        flavorText = "It lives in the mountaintops, feeds at the mountains' feet, and kills anything it finds on the path between."
        imageUri = "https://cards.scryfall.io/normal/front/1/2/124dd668-ad84-45b9-9e04-1ea7cd2d7024.jpg?1783939665"
        ruling("2013-10-17", "Count the number of lands the defending player controls when the ability resolves to determine the value of X.")
    }
}
