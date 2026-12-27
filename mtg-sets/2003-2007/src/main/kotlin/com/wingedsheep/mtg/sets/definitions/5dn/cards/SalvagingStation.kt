package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SalvagingStation = card("Salvaging Station") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Return target noncreature artifact card with mana value 1 or less from your graveyard to the " +
        "battlefield.\n" +
        "Whenever a creature dies, you may untap this artifact."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter(
            GameObjectFilter.Artifact.notCreature().manaValueAtMost(1).ownedByYou(),
            zone = Zone.GRAVEYARD
        ))
        effect = Effects.PutOntoBattlefieldFromGraveyard(t)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).dies()
        optional = true
        effect = Effects.Untap(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "148"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f0336e07-8eaf-4b90-af54-4764e5ba50f2.jpg?1783944375"
    }
}
