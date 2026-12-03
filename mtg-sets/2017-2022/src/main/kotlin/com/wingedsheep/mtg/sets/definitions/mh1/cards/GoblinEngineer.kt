package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GoblinEngineer = card("Goblin Engineer") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Artificer"
    power = 1
    toughness = 2
    oracleText = "When this creature enters, you may search your library for an artifact card, put it " +
        "into your graveyard, then shuffle.\n" +
        "{R}, {T}, Sacrifice an artifact: Return target artifact card with mana value 3 or less from " +
        "your graveyard to the battlefield."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.May(
            Patterns.Library.searchLibrary(
                filter = GameObjectFilter.Artifact,
                destination = SearchDestination.GRAVEYARD,
                shuffleAfter = true,
            )
        )
        description = "When this creature enters, you may search your library for an artifact card, put " +
            "it into your graveyard, then shuffle."
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.Tap, Costs.Sacrifice(GameObjectFilter.Artifact))
        val t = target(
            TargetFilter(
                baseFilter = GameObjectFilter.Artifact.ownedByYou().manaValueAtMost(3),
                zone = Zone.GRAVEYARD
            )
        )
        effect = Effects.PutOntoBattlefieldFromGraveyard(t)
        description = "{R}, {T}, Sacrifice an artifact: Return target artifact card with mana value 3 or " +
            "less from your graveyard to the battlefield."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "128"
        artist = "Jehan Choo"
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a55c4d47-5252-40af-961d-c08bc688028a.jpg?1783933112"
        ruling("2021-03-19", "Because targets are chosen for activated abilities before costs (such as \"Sacrifice an artifact\") are paid, Goblin Engineer's second ability can't target the artifact that will be sacrificed to pay its cost.")
        ruling("2021-03-19", "If a card in a player's graveyard has {X} in its mana cost, X is considered to be 0.")
    }
}
