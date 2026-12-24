package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.effects.PreventionDirection
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter

val ObscuringHaze = card("Obscuring Haze") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "If you control a commander, you may cast this spell without paying its mana cost.\n" +
        "Prevent all damage that would be dealt this turn by creatures your opponents control."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        condition = Conditions.YouControlACommander
    )

    spell {
        effect = Effects.PreventDamage(
            direction = PreventionDirection.FromTarget,
            sources = PreventionSourceFilter.Matching(GameObjectFilter.Creature.opponentControls()),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "61"
        artist = "Campbell White"
        flavorText = "Whether hunter or hunted, Kathril chooses when it is seen."
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c1ae35e6-5401-481a-8104-24f53e3d160f.jpg?1783931210"
        ruling("2020-04-17", "It doesn't matter whose commander you control. Any one will do. If you have two commanders, you just need to control one of them.")
        ruling("2020-04-17", "Once you begin casting this spell, players can't take any other actions until you're done casting it. Notably, they can't try to remove the commander you control to make you pay its cost.")
    }
}
