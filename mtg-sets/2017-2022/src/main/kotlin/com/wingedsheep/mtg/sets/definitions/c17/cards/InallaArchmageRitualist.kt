package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val InallaArchmageRitualist = card("Inalla, Archmage Ritualist") {
    manaCost = "{2}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Human Wizard"
    power = 4
    toughness = 5
    oracleText = "Eminence — Whenever another nontoken Wizard you control enters, if Inalla is in the command zone " +
        "or on the battlefield, you may pay {1}. If you do, create a token that's a copy of that Wizard. " +
        "The token gains haste. Exile it at the beginning of the next end step.\n" +
        "Tap five untapped Wizards you control: Target player loses 7 life."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Permanent.youControl().nontoken().withSubtype(Subtype.WIZARD)).enters()
        triggerZones = setOf(Zone.BATTLEFIELD, Zone.COMMAND)
        interveningIf = Conditions.SourceInZone(Zone.BATTLEFIELD, Zone.COMMAND)
        effect = Effects.MayPay(
            cost = ManaCost.parse("{1}"),
            then = Effects.CreateTokenCopyOfTarget(EffectTarget.TriggeringEntity, exileAtStep = Step.END) then
                Effects.ForEachInCollection(
                    CollectionSlot.CreatedTokens,
                    Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity, Duration.Permanent),
                ),
        )
    }

    activatedAbility {
        cost = Costs.TapPermanents(5, GameObjectFilter.Permanent.withSubtype(Subtype.WIZARD))
        val t = target(Targets.Player)
        effect = Effects.LoseLife(7, t)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "38"
        artist = "Yongjae Choi"
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7c6e803a-451c-4aa6-97a2-400077f32c47.jpg?1783935937"
        ruling("2017-08-25", "You can pay {1} only once each time Inalla's first ability resolves. You can't pay more to get more than one token.")
        ruling("2017-08-25", "Any enters-the-battlefield abilities of the copied creature will trigger when the token enters the battlefield. Any \"As [this creature] enters the battlefield\" or \"[This creature] enters the battlefield with\" abilities of the copied creature will also work.")
        ruling("2017-08-25", "If Inalla enters the battlefield at the same time as other Wizards you control, its ability will trigger for each of those other Wizards.")
        ruling("2017-08-25", "If the copied creature was copying something else, the token enters the battlefield as whatever that permanent was copying.")
        ruling("2017-08-25", "If the copied creature had {X} in its mana cost, X is 0.")
        ruling("2017-08-25", "If the creature that caused Inalla's ability to trigger has already left the battlefield by the time the ability resolves, you can still pay {1}. If you do, you'll create a token with the copiable values of the characteristics of that creature as it last existed on the battlefield.")
        ruling("2017-08-25", "The token copies exactly what was printed on the creature and nothing else (unless that creature was copying something else; see below). It doesn't copy whether that creature was tapped or untapped, whether it had any counters on it or Auras and/or Equipment attached to it, or any non-copy effects that changed its power, toughness, types, color, and so on.")
        ruling("2017-08-25", "To activate Inalla's last ability, you may tap any untapped Wizards you control, including ones you haven't controlled continuously since the beginning of your most recent turn, such as Inalla itself. (Note that tapping the creature doesn't use {T} [the tap symbol].)")
        ruling("2017-08-25", "If a copied creature is legendary, any triggered abilities it has will trigger if appropriate before the \"legend rule\" causes one of those legendary creatures to be put into its owner's graveyard. Those abilities will be put on the stack after the \"legend rule\" is applied.")
        ruling("2017-08-25", "This commander's eminence ability is a triggered ability. The commander must be on the battlefield or in the command zone as the trigger event occurs and also as the triggered ability resolves. If the commander is in an appropriate zone as the trigger event occurs but leaves that zone, the ability won't do anything as it resolves.")
        ruling("2017-08-25", "Notably, if your commander is on the battlefield and its eminence ability triggers, but it's put into the command zone before that ability resolves, that ability won't do anything as it resolves. This is because an object that changes zones is considered a new object.")
    }
}
