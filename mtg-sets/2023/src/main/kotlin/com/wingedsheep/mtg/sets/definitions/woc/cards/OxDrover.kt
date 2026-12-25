package com.wingedsheep.mtg.sets.definitions.woc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter

val OxDrover = card("Ox Drover") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Peasant"
    power = 4
    toughness = 4
    oracleText = "Vigilance\n" +
        "This creature can't be blocked by Oxen.\n" +
        "Whenever this creature enters or attacks, target opponent creates a 2/4 white Ox creature token " +
        "and you draw a card."

    keywords(Keyword.VIGILANCE)

    staticAbility {
        ability = CantBeBlockedBy(GameObjectFilter.Creature.withSubtype("Ox"))
    }

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        val t = target(Targets.Opponent)
        effect = Effects.CreateToken(
            power = 2, toughness = 4, count = 1,
            creatureTypes = setOf("Ox"),
            colors = setOf(Color.WHITE),
            controller = t,
            imageUri = "https://cards.scryfall.io/normal/front/1/5/15e94825-98a8-40f1-8f61-83c79885fec0.jpg?1783915233"
        ) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Filipe Pagliuso"
        flavorText = "\"Ho, Shaggyfoot! Lumpton, pick up those hooves! Edgewall by sundown or I'll sell the lot of you to a witch!\""
        imageUri = "https://cards.scryfall.io/normal/front/b/4/b479be78-da22-41f0-937e-348dc0c7511e.jpg?1783914989"
        ruling("2023-09-01", "If the target opponent is an illegal target by the time Ox Drover's last ability tries to resolve, it won't resolve. They won't create an Ox token, and you won't draw a card.")
    }
}
