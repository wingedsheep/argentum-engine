package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Scampire = card("Scampire") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Employee"
    power = 1
    toughness = 3
    oracleText = "When Scampire enters, you get {TK}, then you may put a sticker on a creature card in your graveyard.\n" +
        "{3}{B}: Return target creature card with a sticker on it from your graveyard to the battlefield. That creature gains haste. Exile it at the beginning of the next end step. Activate only as a sorcery."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.AddCounters(CounterType.TICKET, 1, EffectTarget.Controller) then
            Effects.PutSticker(filter = GameObjectFilter.Creature, zone = Zone.GRAVEYARD)
    }

    activatedAbility {
        cost = Costs.Mana("{3}{B}")
        val creature = target(TargetFilter.CreatureInYourGraveyard.withSticker())
        effect = Effects.Move(creature, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD) then
            Effects.GrantKeyword(Keyword.HASTE, creature, Duration.Permanent) then
            Effects.CreateDelayedTrigger(
                step = Step.END,
                effect = Effects.Exile(creature),
                timing = DelayedTriggerTiming.NEXT_END_STEP
            )
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "89"
        artist = "Armand Baltazar"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/31950e19-83ca-45d4-8ca1-e109b875fd67.jpg?1783920577"
    }
}
