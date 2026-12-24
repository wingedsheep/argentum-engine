package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LokiGodOfLies = card("Loki, God of Lies") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — God Sorcerer Villain"
    power = 3
    toughness = 3
    oracleText = "Whenever you cast a spell that targets only a single creature, gain control of that creature " +
        "until end of turn. If it's your turn, untap that creature and it gains haste until end of turn."

    triggeredAbility {
        trigger = Triggers.you.casts(requires = setOf(SpellCastPredicate.TargetsMatching(GameObjectFilter.Creature, only = true)))
        triggerRestriction = Conditions.TriggeringSpellHasSingleTarget
        effect = Effects.ForEachInCollection(
            CollectionSlot.TriggerCaptured,
            Effects.GainControl(EffectTarget.IterationEntity, Duration.EndOfTurn) then
                Effects.If(Conditions.IsYourTurn, Effects.Untap(EffectTarget.IterationEntity) then
                    Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "512"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b519a04b-64a6-456f-b02a-a54be50342be.jpg?1783903108"
    }
}
