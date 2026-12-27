package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FireNationSalvagers = card("Fire Nation Salvagers") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Soldier"
    power = 3
    toughness = 3
    oracleText = "Menace\n" +
        "When this creature enters, put a +1/+1 counter on target creature or Vehicle you control.\n" +
        "Whenever one or more creatures you control with counters on them deal combat damage to a player, " +
        "put target creature or Vehicle card from that player's graveyard onto the battlefield under your " +
        "control."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(GameObjectFilter.CreatureOrVehicle.youControl()))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
    }

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature.withAnyCounter()).dealCombatDamageToAPlayer()
        val t = target(TargetFilter(GameObjectFilter.CreatureOrVehicle, zone = Zone.GRAVEYARD).ownedByTriggeringPlayer())
        effect = Effects.PutOntoBattlefieldFromGraveyard(t, underYourControl = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "106"
        artist = "Susumu Kuroi"
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fea1319c-7589-480d-a204-65ec68837e59.jpg?1783904824"
        ruling("2025-10-02", "The last ability will trigger once for each player dealt damage by creatures you control. If you deal damage to two opponents, you will be able to target a creature or Vehicle card from each of their graveyards.")
    }
}
