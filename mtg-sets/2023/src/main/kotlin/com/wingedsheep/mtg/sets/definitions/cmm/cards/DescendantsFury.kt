package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.withSubtypeInEachStoredGroup
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder

val DescendantsFury = card("Descendants' Fury") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever one or more creatures you control deal combat damage to a player, you may sacrifice one " +
        "of them. If you do, reveal cards from the top of your library until you reveal a creature card " +
        "that shares a creature type with the sacrificed creature. Put that card onto the battlefield and " +
        "the rest on the bottom of your library in a random order."

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature.youControl()).dealCombatDamageToAPlayer()
        effect = Effects.Pipeline {
            val chosen = chooseUpTo(
                1, triggerCaptured, filter = GameObjectFilter.Creature.youControl(),
                prompt = "Choose a creature that dealt combat damage to sacrifice"
            )
            ifNotEmpty(chosen) {
                val types = gatherSubtypes(chosen)
                sacrifice(chosen)
                val (hit, seen) = gatherUntilMatch(GameObjectFilter.Creature.withSubtypeInEachStoredGroup(types))
                reveal(seen)
                move(hit, CardDestination.ToZone(Zone.BATTLEFIELD))
                toLibraryBottom(exclude(seen, hit), order = CardOrder.Random)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "736"
        artist = "Aldo Domínguez"
        imageUri = "https://cards.scryfall.io/normal/front/5/3/53117fac-5bb0-4bc3-b9ec-f0453c38d7f8.jpg?1783915481"
        ruling("2023-07-28", "If you don't reveal a creature card that shares a creature type with the creature you sacrificed, you'll just reveal and randomize your library.")
        ruling("2023-07-28", "Compare the revealed cards to the creature as it last existed before it was sacrificed, not to the creature card as it exists in its owner's graveyard, to determine which card from your library you put onto the battlefield.")
        ruling("2023-07-28", "If the sacrificed creature has no creature type, no card can share a creature type with it.")
        ruling("2023-07-28", "You'll reveal cards until you find one that shares at least one creature type with the creature you sacrificed. For example, if you sacrificed a Cat Wizard, you'll stop if you reveal a Human Wizard or Cat Soldier.")
    }
}
