package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RenegadeSilent = card("Renegade Silent") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Alien Horror"
    power = 3
    toughness = 3
    oracleText = "At the beginning of your end step, goad up to one target creature you don't control and put a " +
        "+1/+1 counter on this creature. This creature phases out. (Treat it and anything attached to it " +
        "as though they don't exist until your next turn.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        val t = target(TargetFilter.CreatureOpponentControls, optional = true)
        effect = Effects.Goad(t) then Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then Effects.PhaseOut(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "53"
        artist = "Calder Moore"
        flavorText = "\"Silence will fall.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6deb8b33-723d-4927-934c-5d049125d235.jpg?1783914665"
        ruling("2023-10-13", "Phased-out permanents are treated as though they don't exist. They can't be the targets of spells or abilities, their static abilities have no effect on the game, their triggered abilities can't trigger, they can't attack or block, and so on.")
        ruling("2023-10-13", "As Renegade Silent phases out, Auras and Equipment attached to it also phase out at the same time. Those Auras and Equipment will phase in at the same time Renegade Silent does, and they'll phase in still attached to Renegade Silent. Similarly, it will phase in with any counters it had on it.")
        ruling("2023-10-13", "Permanents phase back in during their controller's untap step, immediately before that player untaps their permanents. Creatures that phase in this way are able to attack and pay a cost of {T} during that turn.")
        ruling("2023-10-13", "If an opponent gains control of your Renegade Silent until end of turn, it will phase out while they still have control of it. The control-changing effect ends while it is phased out, and it phases in under your control as that opponent's next untap step begins. If they leave the game before their next untap step, Renegade Silent phases in as the next untap step begins after their turn would have begun.")
        ruling("2023-10-13", "Choices made for permanents as they entered the battlefield are remembered when they phase in.")
        ruling("2023-10-13", "Any continuous effects with a \"for as long as\" duration, such as that of Mind Flayer, ignore phased-out objects. If ignoring those objects causes the effect's conditions to no longer be met, the duration will expire.")
        ruling("2023-10-13", "Phasing out doesn't cause any \"leaves the battlefield\" abilities to trigger. Similarly, phasing in won't cause any \"enters the battlefield\" abilities to trigger.")
    }
}
