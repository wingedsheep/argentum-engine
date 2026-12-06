package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CompelledAction
import com.wingedsheep.sdk.scripting.OpponentsCantCauseYouTo

/**
 * Tajuru Preserver
 * {1}{G}
 * Creature — Elf Shaman
 * 2/1
 *
 * Spells and abilities your opponents control can't cause you to sacrifice permanents.
 */
val TajuruPreserver = card("Tajuru Preserver") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Shaman"
    power = 2
    toughness = 1
    oracleText = "Spells and abilities your opponents control can't cause you to sacrifice permanents."

    staticAbility {
        ability = OpponentsCantCauseYouTo(setOf(CompelledAction.SACRIFICE))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "211"
        artist = "rk post"
        flavorText = "\"No more blood shall be spilled to satisfy another's deluded lust for power.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c8d03346-0802-4058-b89e-1b6076963c8e.jpg?1783941958"

        ruling("2010-06-15", "As a spell or ability an opponent controls resolves, if it would force you to sacrifice a permanent (as the annihilator ability does), you just don't. That part of the effect does nothing. If that spell or ability gives you the option to sacrifice a permanent (as Prowling Pangolin's ability does), you can't take that option.")
        ruling("2010-06-15", "If a spell or ability an opponent controls instructs you to perform an action unless you sacrifice a permanent (as Ogre Marauder does), you can't choose to sacrifice a permanent. You must perform the action. On the other hand, if a spell or ability an opponent controls instructs you to sacrifice a permanent unless you perform an action (as Rishadan Brigand does), you can choose whether or not to perform the action. If you don't perform the action, nothing happens, since you can't sacrifice any permanents.")
        ruling("2010-06-15", "You may still sacrifice permanents to pay the costs of spells you cast and abilities you activate, or because a resolving spell or ability you control instructs or allows you to do so. Notably, you may still sacrifice Eldrazi Spawn creature tokens for mana.")
        ruling("2010-06-15", "This ability affects only sacrifices. It won't stop a creature from being put into the graveyard due to lethal damage or having 0 toughness, and it won't stop a permanent from being put into the graveyard due to the \"legend rule.\" None of these are sacrifices; they're the result of game rules.")
    }
}
