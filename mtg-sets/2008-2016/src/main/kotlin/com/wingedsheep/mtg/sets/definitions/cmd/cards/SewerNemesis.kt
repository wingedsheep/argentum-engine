package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SewerNemesis = card("Sewer Nemesis") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror"
    oracleText = "As this creature enters, choose a player.\n" +
        "Sewer Nemesis's power and toughness are each equal to the number of cards in the chosen player's " +
        "graveyard.\n" +
        "Whenever the chosen player casts a spell, that player mills a card."

    replacementEffect(EntersWithChoice(ChoiceType.PLAYER))
    dynamicStats(DynamicAmounts.count(Player.ChosenPlayer, Zone.GRAVEYARD))
    triggeredAbility {
        trigger = Triggers.player(Player.ChosenPlayer).casts()
        effect = Patterns.Library.mill(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "98"
        artist = "Nils Hamm"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b2aaca2-2aed-49a7-b001-cd603ac81fc0.jpg?1783941219"
        ruling("2011-09-22", "If the chosen player leaves the game, Sewer Nemesis's power and toughness each become 0. Unless another effect is raising its toughness above 0, it will be put into its owner's graveyard as a state-based action.")
    }
}
