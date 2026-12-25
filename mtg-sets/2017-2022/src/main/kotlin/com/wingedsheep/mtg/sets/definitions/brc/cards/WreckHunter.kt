package com.wingedsheep.mtg.sets.definitions.brc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val WreckHunter = card("Wreck Hunter") {
    manaCost = "{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Artificer"
    power = 2
    toughness = 2
    oracleText = "Flash\n" +
        "When this creature enters, choose target player. You create a tapped Powerstone token for each " +
        "nonland card in that player's graveyard that was put there from the battlefield this turn. (It's " +
        "an artifact with \"{T}: Add {C}. This mana can't be spent to cast a nonartifact spell.\")"

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        target(Targets.Player)
        val count = DynamicAmounts.zone(
            Player.TargetPlayer, Zone.GRAVEYARD, GameObjectFilter.Nonland.putIntoGraveyardFromBattlefieldThisTurn()
        ).count()
        effect = Effects.CreatePowerstone(count, tapped = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Josu Hernaiz"
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b9a21809-84cb-45f4-8314-80055983450d.jpg?1783919719"
        ruling("2022-10-14", "Although all the cards in The Brothers’ War that create Powerstone tokens create a tapped Powerstone token, entering the battlefield tapped isn’t part of the token’s definition. Notably, if you create a token that is a copy of a Powerstone token, the token copy won’t enter the battlefield tapped.")
        ruling("2022-10-14", "Powerstone tokens are a kind of predefined token. Each one has the artifact subtype “Powerstone” and the ability “{T}: Add {C}. This mana can’t be spent to cast a nonartifact spell.”")
        ruling("2022-10-14", "You can use the {C} added by a Powerstone token on anything that isn’t a nonartifact spell. This includes paying costs to activate abilities of both artifact and nonartifact permanents, paying ward costs, and so on.")
    }
}
