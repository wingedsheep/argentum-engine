package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.references.Player

val AssimilationAssessor = card("Assimilation Assessor") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Borg"
    power = 5
    toughness = 5
    oracleText = "When this creature enters, exile target opponent's graveyard.\n" +
        "Whenever this creature attacks, assimilate a creature card exiled with it. (Put it onto the " +
        "battlefield under your control with a +1/+1 counter. It's a Borg artifact creature and loses all " +
        "other creature types.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        target(Targets.Opponent)
        effect = Effects.Pipeline {
            val graveyard = gather(Zone.GRAVEYARD, Player.TargetOpponent)
            exile(graveyard, linkToSource = true)
        }
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val pool = gather(CardSource.FromLinkedExile())
            ifNotEmpty(pool, filter = GameObjectFilter.Creature) {
                val chosen = chooseExactly(1, from = pool, filter = GameObjectFilter.Creature)
                move(
                    chosen, CardDestination.ToZone(Zone.BATTLEFIELD),
                    addCounterType = CounterType.PLUS_ONE_PLUS_ONE,
                    entersWith = EntersWithCharacteristics.assimilated()
                )
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "56"
        artist = "Miklós Ligeti"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0d1f1428-a912-4c42-a0bc-4e4cb5bdd1b1.jpg?1793020958"
        ruling("2026-10-07", "The assimilated creature or creature card loses any other creature types it has, but it keeps any other supertypes, types, and subtypes it has. For example, if a Dryad Arbor (a Land Creature – Forest Dryad) is assimilated, it will be an Artifact Land Creature – Forest Borg.")
    }
}
