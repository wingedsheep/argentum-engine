package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CaptainNGhathrod = card("Captain N'ghathrod") {
    manaCost = "{3}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Horror Pirate"
    power = 3
    toughness = 6
    oracleText = "Horrors you control have menace.\n" +
        "Whenever a Horror you control deals combat damage to a player, that player mills that many cards.\n" +
        "At the beginning of your end step, choose target artifact or creature card in an opponent's " +
        "graveyard that was put there from their library this turn. Put it onto the battlefield under your " +
        "control."

    staticAbility {
        ability = GrantKeyword(Keyword.MENACE, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Horror")))
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withSubtype("Horror")).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Patterns.Library.mill(DynamicAmounts.triggerDamageAmount(), EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        val t = target(TargetFilter(((GameObjectFilter.Artifact or GameObjectFilter.Creature).withStatePredicate(StatePredicate.PutIntoGraveyardFromLibraryThisTurn)).ownedByOpponent(), zone = Zone.GRAVEYARD))
        effect = Effects.Move(t, Zone.BATTLEFIELD, controllerOverride = EffectTarget.Controller, fromZone = Zone.GRAVEYARD)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "640"
        artist = "Andrey Kuzinskiy"
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f512c364-9512-4566-aa96-4a2884ec6230.jpg?1783922523"
    }
}
