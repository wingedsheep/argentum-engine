package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.namedFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Surgical Extraction — New Phyrexia #74
 * {B/P} · Instant
 *
 * The targeted card isn't exiled on its own: it is one of the cards found by the search, so it may
 * be left in the graveyard like any other match. Only a card you own makes this a search of your
 * own library, the event "whenever a player searches their library" watches.
 */
val SurgicalExtraction = card("Surgical Extraction") {
    manaCost = "{B/P}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "({B/P} can be paid with either {B} or 2 life.)\n" +
        "Choose target card in a graveyard other than a basic land card. Search its owner's " +
        "graveyard, hand, and library for any number of cards with the same name as that card and " +
        "exile them. Then that player shuffles."

    spell {
        target(TargetFilter.CardInGraveyard.nonbasic())
        val owner = Player.OwnerOf("target card")
        effect = Effects.Pipeline {
            val targetCard = gather(CardSource.ChosenTargets)
            val cardName = storeCardName(targetCard)
            val matches = gather(
                CardSource.FromMultipleZones(
                    zones = listOf(Zone.GRAVEYARD, Zone.HAND, Zone.LIBRARY),
                    player = owner,
                    filter = GameObjectFilter.Any.namedFromVariable(cardName)
                ),
                search = true
            )
            val selected = chooseAnyNumber(
                from = matches,
                prompt = "Choose any number of cards with that name to exile",
                showAllCards = true,
                alwaysPrompt = true
            )
            exile(selected, owner = owner)
            run(Effects.ShuffleLibrary(target = EffectTarget.PlayerRef(owner)))
            run(
                Effects.If(
                    Conditions.TargetMatchesFilter(GameObjectFilter.Any.ownedByYou()),
                    EmitLibrarySearchedEventEffect
                )
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "74"
        artist = "Steven Belledin"
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dca7e072-edb5-4f7e-bdec-a3a393053c80.jpg?1783941310"
        ruling(
            "2011-06-01",
            "\"Any number of cards\" means just that. If you wish, you can choose to leave some or " +
                "all of the cards with the same name as the targeted card, including that card, in " +
                "the zone they're in."
        )
    }
}
