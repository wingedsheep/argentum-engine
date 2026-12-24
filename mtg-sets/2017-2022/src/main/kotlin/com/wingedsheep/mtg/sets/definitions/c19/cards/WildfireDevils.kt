package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val WildfireDevils = card("Wildfire Devils") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Devil"
    power = 4
    toughness = 2
    oracleText = "When this creature enters and at the beginning of your upkeep, choose a player at random. That " +
        "player exiles an instant or sorcery card from their graveyard. Copy that card. You may cast the " +
        "copy without paying its mana cost."

    val exileAndCopy = Effects.Pipeline {
        val players = collectFrom(Player.Each) { storePlayer() }
        val selected = chooseRandom(1, players)
        val exiled = collectFrom(selected.asPlayers) {
            val spells = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, GameObjectFilter.InstantOrSorcery))
            val picked = chooseExactly(1, spells, prompt = "Choose an instant or sorcery card to exile")
            moveTracked(picked, CardDestination.ToZone(Zone.EXILE))
        }
        ifNotEmpty(exiled) {
            val copy = copyCards(exiled)
            run(Effects.May(
                Effects.CastFromCollectionWithoutPayingCost(copy),
                descriptionOverride = "You may cast the copy without paying its mana cost.",
            ))
        }
    }
    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = exileAndCopy
    }
    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = exileAndCopy
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Izzy"
        flavorText = "Devils sow grief and harvest glee."
        imageUri = "https://cards.scryfall.io/normal/front/0/9/09eb879c-5caf-4d6d-b340-5b99ffeefc3a.jpg?1783932804"
        ruling("2019-08-23", "You can cast the copy only as the triggered ability resolves. If you don’t want to cast it at that time (or you can’t cast it, perhaps because there are no legal targets available), the copy ceases to exist. You can’t cast it later.")
        ruling("2019-08-23", "The copy of the card is created in exile and cast from exile, not from a graveyard.")
        ruling("2019-08-23", "The chosen player chooses which card to exile from their graveyard.")
        ruling("2019-08-23", "You can cast the copy during the resolution of the triggered ability if it’s a sorcery, no matter whose turn it is or which phase it is.")
        ruling("2019-08-23", "If a spell has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2019-08-23", "If you cast a card “without paying its mana cost,” you can’t choose to cast it for any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, such as that of Momentous Fall, you must pay those to cast the card.")
        ruling("2019-08-23", "You choose a player at random and they exile a card all while the triggered ability is resolving. No player may take any actions between the two or between exiling the card and you copying and casting it.")
        ruling("2019-08-23", "If the chosen player has no instant or sorcery cards in their graveyard, Wildfire Devils’s ability does nothing. You don’t pick a different player.")
    }
}
