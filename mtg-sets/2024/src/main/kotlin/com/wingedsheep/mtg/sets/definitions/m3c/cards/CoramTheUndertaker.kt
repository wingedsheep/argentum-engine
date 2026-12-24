package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player

val CoramTheUndertaker = card("Coram, the Undertaker") {
    manaCost = "{1}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Legendary Creature — Human Warrior"
    power = 0
    toughness = 5
    oracleText = "Coram gets +X/+0, where X is the greatest power among creature cards in all graveyards.\n" +
        "Whenever Coram attacks, each player mills a card.\n" +
        "During each of your turns, you may play a land and cast a spell from among cards in graveyards " +
        "that were put there from libraries this turn."

    staticAbility {
        ability = GrantDynamicStats(GroupFilter.source(), DynamicAmounts.zone(Player.Each, Zone.GRAVEYARD, GameObjectFilter.Creature).maxPower(), DynamicAmounts.fixed(0))
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ForEachPlayer(Player.Each, Patterns.Library.mill(1))
    }

    staticAbility {
        ability = MayCastFromGraveyard(
            filter = GameObjectFilter.Any.withStatePredicate(StatePredicate.PutIntoGraveyardFromLibraryThisTurn),
            duringYourTurnOnly = true,
            oncePerTurn = true,
            playsLands = true,
            fromAnyGraveyard = true,
            separateLandAllowance = true,
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "7"
        artist = "Kai Carpenter"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab5cfb0c-8e95-4d2d-9e23-cf58c1c7e51c.jpg?1783911437"
        ruling("2024-06-07", "If you play a land or cast a spell from a graveyard using another permission, it won't stop you from using Coram's permission to do the same thing later in the turn, provided you haven't already done so.")
        ruling("2024-06-07", "You pay all costs and follow all timing rules for lands played and spells cast this way.")
        ruling("2024-06-07", "The value of X will change as the greatest power among creature cards in all graveyards changes.")
        ruling("2024-06-07", "If it's your turn, you control Coram, and another player has permission to play a card in a graveyard that was put there from a library this turn (perhaps because it's an instant card they own that has flashback), whoever gets priority sooner will have the first chance to play that card. In most cases, this will be you, since the active player receives priority after a spell or ability resolves.")
        ruling("2024-06-07", "Coram's first ability applies only while it is on the battlefield. In all other zones, its power is 0.")
        ruling("2024-06-07", "If you play a land, cast a spell, or both using the permission granted by Coram's last ability and then have a new Coram come under your control in the same turn, you can still play a land, cast a spell, or both using the new Coram's permission.")
        ruling("2024-06-07", "Once you begin to cast a spell this way, losing control of Coram won't affect it. You can finish casting it as normal.")
    }
}
