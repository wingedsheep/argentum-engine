package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player

val YouWillKnowTrueSuffering = card("You Will Know True Suffering") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, it deals damage equal to your commander's mana value to each noncommander creature your opponents control."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        effect = Effects.Pipeline {
            val commanders = gather(
                CardSource.FromMultipleZones(
                    zones = listOf(Zone.COMMAND, Zone.BATTLEFIELD, Zone.GRAVEYARD, Zone.EXILE, Zone.HAND, Zone.LIBRARY, Zone.STACK),
                    player = Player.Each,
                    filter = GameObjectFilter.Any.commander().ownedByYou()
                )
            )
            val commander = chooseExactly(1, commanders, prompt = "Choose your commander").asTarget
            val noncommanders = GameObjectFilter.Creature.opponentControls()
                .withStatePredicate(StatePredicate.Not(StatePredicate.IsCommander))
            run(Patterns.Group.dealDamageToAll(DynamicAmounts.manaValueOf(commander), GroupFilter(noncommanders)))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "363"
        artist = "Pavel Kolomeyets"
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6fcc93c4-5aa8-42d8-8895-23a5bc4adf7c.jpg?1783909529"
        ruling("2024-09-20", "If you have more than one commander (because of a partner ability, for example), you choose one of your commanders when the ability resolves to determine how much damage the ability deals.")
    }
}
