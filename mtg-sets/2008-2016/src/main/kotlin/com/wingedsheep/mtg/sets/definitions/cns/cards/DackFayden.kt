package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DackFayden = card("Dack Fayden") {
    manaCost = "{1}{U}{R}"
    colorIdentity = "RU"
    typeLine = "Legendary Planeswalker — Dack"
    oracleText = "+1: Target player draws two cards, then discards two cards.\n" +
        "−2: Gain control of target artifact.\n" +
        "−6: You get an emblem with \"Whenever you cast a spell that targets one or more permanents, gain control of those permanents.\""

    startingLoyalty = 3

    loyaltyAbility(1) {
        description = "Target player draws two cards, then discards two cards."
        val t = target(Targets.Player)
        effect = Effects.DrawCards(2, t) then Effects.Discard(2, t)
    }

    loyaltyAbility(-2) {
        description = "Gain control of target artifact."
        effect = Effects.GainControl(target(TargetFilter.Artifact))
    }

    loyaltyAbility(-6) {
        description = "You get an emblem with \"Whenever you cast a spell that targets one or more permanents, gain control of those permanents.\""
        effect = Effects.CreateGlobalTriggeredAbility(
            emblem = true,
            ability = TriggeredAbility.create(
                trigger = Triggers.you.casts(
                    requires = setOf(SpellCastPredicate.TargetsMatching(GameObjectFilter.Permanent.onBattlefield()))
                ),
                effect = Effects.ForEachInCollection(
                    CollectionSlot.TriggerCaptured, Effects.GainControl(EffectTarget.IterationEntity)
                )
            ),
            descriptionOverride = "Whenever you cast a spell that targets one or more permanents, gain control of those permanents."
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "42"
        artist = "Eric Deschamps"
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3fcb7810-1054-4001-855c-6e17939b3d3f.jpg?1783939372"
        ruling("2016-06-08", "If you gain control of a permanent, and you leave the game, the control-changing effect will end. Unless there's another control-changing effect affecting that permanent, it will return to its owner's control.")
        ruling("2016-06-08", "If you gain control of a permanent another player owns, and that player leaves the game, the permanent will also leave the game.")
        ruling("2016-06-08", "The effect of Dack's second ability and the effect of the emblem's ability last indefinitely. You won't lose control of the permanents if Dack leaves the battlefield.")
        ruling("2016-06-08", "The targeted player draws two cards and discards two cards all while Dack's first ability is resolving. Nothing can happen between the two, and no player may choose to take actions.")
        ruling("2016-06-08", "The ability of Dack's emblem will resolve before the spell that caused it to trigger.")
    }
}
