package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheFifthDoctor = card("The Fifth Doctor") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Time Lord Doctor"
    power = 2
    toughness = 2
    oracleText = "Peaceful Coexistence — At the beginning of your end step, put a +1/+1 counter on each creature " +
        "you control that didn't attack or enter this turn. Untap those creatures."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.youControl().didntAttackThisTurn().withStatePredicate(StatePredicate.Not(StatePredicate.EnteredThisTurn()))), Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity) then Effects.Untap(EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "127"
        artist = "Jake Murray"
        flavorText = "\"When did you last have the pleasure of smelling a flower, watching a sunset, eating a well-prepared meal?\""
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2f548f4b-77b9-47bb-b262-a851fdf0124f.jpg?1783914636"
        ruling("2023-10-13", "Unlike other creature types in Magic that are each only one word, the two words \"Time Lord\" represent a single creature subtype. Time Lord is the only two-word creature type.")
        ruling("2023-10-13", "Neither \"Time\" nor \"Lord\" are creature types. Some older cards were printed with the subtype \"Lord,\" but all of those cards have updated Oracle card text that removed that type.")
        ruling("2023-10-13", "If an effect instructs you to choose a creature type, you may choose Time Lord.")
    }
}
