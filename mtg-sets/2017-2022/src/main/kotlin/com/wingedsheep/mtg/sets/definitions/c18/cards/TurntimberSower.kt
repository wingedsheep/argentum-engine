package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TurntimberSower = card("Turntimber Sower") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Druid"
    power = 3
    toughness = 3
    oracleText = "Whenever one or more land cards are put into your graveyard from anywhere, create a 0/1 green " +
        "Plant creature token.\n" +
        "{G}, Sacrifice three creatures: Return target land card from your graveyard to your hand."

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Land).putIntoYourGraveyard()
        effect = Effects.CreateToken(
            power = 0, toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Plant"),
            imageUri = "https://cards.scryfall.io/normal/front/8/4/84fcc620-a467-47ce-bbbe-387bad7619ab.jpg?1783934351",
        )
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{G}"),
            Costs.SacrificePermanents(GameObjectFilter.Creature, minCount = 3, maxCount = 3),
        )
        val t = target(TargetFilter(GameObjectFilter.Land.ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.ReturnToHandFromGraveyard(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Craig J Spearing"
        flavorText = "\"Zendikar's wounds can be healed.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cf2e7201-8dd9-4837-a472-b72050b65a8e.jpg?1783934330"
        ruling("2018-07-13", "If multiple land cards are put into your graveyard at once, Turntimber Sower's first ability triggers only once. This could happen because an effect put them there from your library at once, or because they were destroyed at the same time (such as two land creatures that were dealt lethal combat damage), for example.")
    }
}
