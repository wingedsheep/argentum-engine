package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TerraHeraldOfHope = card("Terra, Herald of Hope") {
    manaCost = "{R}{W}{B}"
    colorIdentity = "WBR"
    typeLine = "Legendary Creature — Human Wizard Warrior"
    power = 3
    toughness = 3
    oracleText = "Trance — At the beginning of combat on your turn, mill two cards. Terra gains flying until end of " +
        "turn.\n" +
        "Whenever Terra deals combat damage to a player, you may pay {2}. When you do, return target " +
        "creature card with power 3 or less from your graveyard to the battlefield tapped."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Patterns.Library.mill(2) then
            Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.ReflexiveTrigger(
            action = Effects.PayMana("{2}"),
            optional = true,
        ) {
            val t = target(TargetFilter((GameObjectFilter.Creature.powerAtMost(3)).ownedByYou(), zone = Zone.GRAVEYARD))
            effect = Effects.Move(t, Zone.BATTLEFIELD, ZonePlacement.Tapped, fromZone = Zone.GRAVEYARD)
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "4"
        artist = "Marta Nael"
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5aa1a2d7-6133-41a9-9662-9008d1309935.jpg?1783906373"
        ruling("2025-06-06", "You don't choose a target for Terra's last ability at the time it triggers. Rather, a second \"reflexive\" ability triggers when you pay {2} this way. You choose a target for that ability as it goes on the stack. Each player may respond to this triggered ability as normal.")
    }
}
