package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CardsInZonesCantBeTargeted
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ShieldingPlax = card("Shielding Plax") {
    manaCost = "{2}{G/U}"
    colorIdentity = "UG"
    typeLine = "Enchantment — Aura"
    oracleText = "({G/U} can be paid with either {G} or {U}.)\n" +
        "Enchant creature\n" +
        "When this Aura enters, draw a card.\n" +
        "Enchanted creature can't be the target of spells or abilities your opponents control."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(1)
    }

    staticAbility {
        ability = CardsInZonesCantBeTargeted(
            zones = setOf(Zone.BATTLEFIELD),
            filter = GameObjectFilter.Creature.attachedToBySource(),
            sourceController = Player.EachOpponent
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "147"
        artist = "Brian Hagan"
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aa2f90be-e76c-4e74-898e-d2848e345599.jpg?1783943388"
        ruling("2013-04-15", "This is not the same as hexproof. If, for example, you target one of your opponent's creatures, your opponents won't be able to target their own creature with spells or abilities.")
        ruling("2018-12-07", "If the target creature is an illegal target by the time Shielding Plax tries to resolve, the Aura spell doesn't resolve. It won't enter the battlefield, so its enters-the-battlefield ability won't trigger.")
    }
}
