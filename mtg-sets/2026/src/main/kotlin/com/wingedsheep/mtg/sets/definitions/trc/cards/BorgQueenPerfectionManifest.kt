package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BorgQueenPerfectionManifest = card("Borg Queen, Perfection Manifest") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Artifact Creature — Borg Noble"
    power = 1
    toughness = 4
    oracleText = "Artifact creatures you control get +2/+0.\n" +
        "When Borg Queen enters, assimilate target creature card from an opponent's graveyard. (Put it " +
        "onto the battlefield under your control with a +1/+1 counter. It's a Borg artifact creature and " +
        "loses all other creature types.)"

    staticAbility {
        ability = ModifyStats(2, 0, GroupFilter(GameObjectFilter.ArtifactCreature.youControl()))
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(GameObjectFilter.Creature.ownedByOpponent(), zone = Zone.GRAVEYARD))
        effect = Effects.Assimilate(t, fromZone = Zone.GRAVEYARD)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "197"
        artist = "PINDURSKI"
        flavorText = "\"I am the beginning, the end, the one who is many. I am the Borg.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cb07e5e4-154e-4ba5-85a4-ecc78f1555d2.jpg?1784036713"
        ruling("2026-10-07", "The assimilated creature or creature card loses any other creature types it has, but it keeps any other supertypes, types, and subtypes it has. For example, if a Dryad Arbor (a Land Creature – Forest Dryad) is assimilated, it will be an Artifact Land Creature – Forest Borg.")
    }
}
