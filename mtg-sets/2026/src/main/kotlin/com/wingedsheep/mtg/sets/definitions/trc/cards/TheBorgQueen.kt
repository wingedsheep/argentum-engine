package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val TheBorgQueen = card("The Borg Queen") {
    manaCost = "{4}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Artifact Creature — Borg Noble"
    power = 4
    toughness = 4
    oracleText = "Artifact creatures you control get +2/+2.\n" +
        "Whenever The Borg Queen enters or attacks, target opponent exiles cards from the top of their " +
        "library until they exile a creature card. Assimilate that card. They put the rest on the bottom " +
        "in a random order. (To assimilate a card, put it onto the battlefield under your control with a " +
        "+1/+1 counter. It's a Borg artifact creature and loses all other creature types.)"

    staticAbility {
        ability = ModifyStats(2, 2, GroupFilter(GameObjectFilter.ArtifactCreature.youControl()))
    }

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        target(Targets.Opponent)
        effect = Effects.Pipeline {
            val (creature, seen) = gatherUntilMatch(GameObjectFilter.Creature, player = Player.TargetOpponent)
            exile(seen)
            ifNotEmpty(creature) {
                run(Effects.Assimilate(creature.asTarget, fromZone = Zone.EXILE))
            }
            toLibraryBottom(exclude(seen, creature), Player.TargetOpponent, order = CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "Jodie Muir"
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8ed939ba-bf8d-4a68-ae9f-f8ca4eb301ab.jpg?1792507909"
        ruling("2026-10-07", "The assimilated creature or creature card loses any other creature types it has, but it keeps any other supertypes, types, and subtypes it has. For example, if a Dryad Arbor (a Land Creature – Forest Dryad) is assimilated, it will be an Artifact Land Creature – Forest Borg.")
    }
}
