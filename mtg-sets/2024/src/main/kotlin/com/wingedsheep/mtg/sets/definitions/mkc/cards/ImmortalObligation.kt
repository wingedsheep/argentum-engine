package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanOnlyBlockCreaturesWith
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.Goaded
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ImmortalObligation = card("Immortal Obligation") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Return target creature card from an opponent's graveyard to the battlefield under their control " +
        "with a duty counter on it. For as long as that creature has a duty counter on it, it is goaded, " +
        "can't attack you or a permanent you control, and can't block creatures you control."

    val duration = Duration.WhileAffectedHasCounter(CounterType.DUTY)
    val others = GameObjectFilter.Creature.withControllerPredicate(
        ControllerPredicate.Not(ControllerPredicate.ControlledByReferencedPlayer(EffectTarget.Controller))
    )

    spell {
        val t = target(TargetFilter(GameObjectFilter.Creature.ownedByOpponent(), zone = Zone.GRAVEYARD))
        effect = Effects.Move(
            t, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD,
            controllerOverride = EffectTarget.PlayerRef(Player.OwnerOf("that card", t)), addCounterType = CounterType.DUTY,
        ) then Effects.GrantStaticAbility(Goaded(GroupFilter.source()), t, duration, gainsAbility = false) then
            Effects.GrantStaticAbility(CantAttackYou(coversPlaneswalkers = true, coversBattles = true), t, duration, gainsAbility = false) then
            Effects.GrantStaticAbility(CanOnlyBlockCreaturesWith(others), t, duration, gainsAbility = false)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Nino Vecia"
        flavorText = "Death is no reprieve from an Orzhov debt."
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bdadc60f-942f-47e2-b8fc-51deb3d0b86d.jpg?1783913052"
    }
}
