package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JinSakaiGhostOfTsushima = card("Jin Sakai, Ghost of Tsushima") {
    manaCost = "{1}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Creature — Human Samurai"
    power = 2
    toughness = 4
    oracleText = "Whenever Jin Sakai deals combat damage to a player, draw a card.\n" +
        "Whenever a creature you control attacks a player, if no other creatures are attacking that player, choose one —\n" +
        "• Standoff — It gains double strike until end of turn.\n" +
        "• Ghost — It can't be blocked this turn."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.DrawCards(1)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).attacks(setOf(AttackPredicate.AloneAgainstPlayer))
        // A creature put onto the battlefield attacking in response can spoil the condition.
        interveningIf = Conditions.AnyPlayerControls(
            GameObjectFilter.Creature.notTriggeringEntity().attackingPlayer(EffectTarget.AttackedBy()),
            negate = true
        )
        effect = ModalEffect.chooseOne(
            mode("Standoff — It gains double strike until end of turn") {
                effect = Effects.GrantKeyword(Keyword.DOUBLE_STRIKE, EffectTarget.TriggeringEntity)
            },
            mode("Ghost — It can't be blocked this turn") {
                effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, EffectTarget.TriggeringEntity)
            }
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2226"
        artist = "Dominik Mayer"
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9f52160b-dcc0-4ab8-b8b2-b576b1688d57.jpg?1783905122"
    }
}
