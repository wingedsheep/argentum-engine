package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.DraftField
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val AetherSearcher = card("Aether Searcher") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 6
    toughness = 4
    oracleText = "Reveal this card as you draft it. Reveal the next card you draft and note its name.\n" +
        "When this creature enters, you may search your hand and/or library for a card with a name noted as you drafted cards named Aether Searcher. You may cast it without paying its mana cost. If you search your library this way, shuffle."

    draftAbility = DraftAbility.AETHER_SEARCHER

    val noted = GameObjectFilter.Any.inDraftRecord(DraftAbility.AETHER_SEARCHER, DraftField.NAME)

    fun search(includeLibrary: Boolean) = Effects.Pipeline {
        val zones = if (includeLibrary) listOf(Zone.HAND, Zone.LIBRARY) else listOf(Zone.HAND)
        val cards = gather(CardSource.FromMultipleZones(zones, Player.You, noted), search = includeLibrary)
        val selected = chooseUpTo(1, cards, prompt = "Find a card with a name you noted")
        ifNotEmpty(selected) {
            run(Effects.May(Effects.CastFromCollectionWithoutPayingCost(selected)))
        }
        if (includeLibrary) {
            run(Effects.ShuffleLibrary())
            run(Effects.EmitLibrarySearched())
        }
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.May(
            search(includeLibrary = true),
            otherwise = Effects.May(search(includeLibrary = false), prompt = "Search your hand?"),
            prompt = "Search your hand and library?"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "53"
        artist = "James Paick"
        imageUri = "https://cards.scryfall.io/normal/front/9/4/94dcff94-9f25-4ca9-a1f1-5d97de4ab9df.jpg?1783939370"
        ruling("2014-05-29", "You cast the card before shuffling your library (if it was searched). In some very rare cases, you may need to take actions involving your library while casting the card. For example, if it has an additional cost and you activate Deranged Assistant's ability (\"{T}, Put the top card of your library into your graveyard: Add {C}.\") to pay for it, you must maintain the order of your library while you search it.")
        ruling("2014-05-29", "If you cast a card \"without paying its mana cost,\" you can't pay alternative costs such as overload costs. You can pay additional costs such as kicker costs. If the card has mandatory additional costs, you must pay those.")
        ruling("2014-05-29", "If Aether Searcher leaves the battlefield before its ability resolves, you'll still be able to search for the named card and cast it.")
        ruling("2014-05-29", "When casting a card this way, ignore timing restrictions based on the card's type. Other timing restrictions, such as \"Cast [this spell] only during combat,\" must be followed.")
        ruling("2014-05-29", "If Aether Searcher is the last card you draft in any draft round other than the last one, you'll reveal the first card you draft in the following draft round and note its name.")
        ruling("2014-05-29", "If the card you draft after Aether Searcher is a land card, you won't be able to play that land using Aether Searcher's ability.")
        ruling("2014-05-29", "If the card has {X} in its mana cost, you must choose 0 as its value.")
        ruling("2014-05-29", "If an Aether Searcher owned by another player enters the battlefield under your control, you can search for a card you've named while drafting a card named Aether Searcher, not a card named by its owner. Unless you also drafted a card named Aether Searcher, you won't cast a card.")
        ruling("2014-05-29", "If Aether Searcher is the last card you draft, there won't be a noted name. You can still search your hand and/or library when it enters the battlefield, but you won't cast any card this way unless you also drafted an Aether Searcher and noted a card then.")
    }
}
