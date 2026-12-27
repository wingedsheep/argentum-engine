package com.wingedsheep.mtg.sets.definitions.jmp.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.AfterResolveDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ScholarOfTheLostTrove = card("Scholar of the Lost Trove") {
    manaCost = "{5}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Sphinx"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "When this creature enters, you may cast target instant, sorcery, or artifact card from your graveyard without paying its mana cost. If an instant or sorcery spell cast this way would be put into your graveyard, exile it instead."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val spells = GameObjectFilter.Instant or GameObjectFilter.Sorcery
        target(TargetFilter((spells or GameObjectFilter.Artifact).ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.Pipeline {
            val chosen = gather(CardSource.ChosenTargets)
            run(Effects.May(Effects.CastFromCollectionWithoutPayingCost(
                chosen, insteadOfGraveyard = AfterResolveDestination.EXILE,
                redirectSpellTypes = setOf(CardType.INSTANT, CardType.SORCERY)
            )))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Volkan Baǵa"
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aa254a86-3c30-408d-9c14-befd472f9740.jpg?1783930505"
        ruling("2020-06-23", "If a spell has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2020-06-23", "If you wish to cast the target card, you must cast it while the triggered ability is resolving. You can’t cast it later in the turn.")
        ruling("2020-06-23", "If you cast an artifact spell this way, it won’t be exiled if it would be put into your graveyard this turn.")
        ruling("2020-06-23", "If you cast a spell “without paying its mana cost,” you can’t choose to cast it for any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, those must be paid to cast the spell.")
    }
}
