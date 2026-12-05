package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Bojuka Brigand
 * {1}{B}
 * Creature — Human Warrior Ally
 * 1/1
 * This creature can't block.
 * Whenever this creature or another Ally you control enters, you may put a +1/+1 counter on this creature.
 *
 * "This creature or another Ally you control" is exactly "an Ally you control" — the source is itself
 * an Ally — so the trigger is an Ally-filtered enters event, which also fires on this creature's own
 * arrival.
 */
val BojukaBrigand = card("Bojuka Brigand") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Warrior Ally"
    power = 1
    toughness = 1
    oracleText = "This creature can't block.\n" +
        "Whenever this creature or another Ally you control enters, you may put a +1/+1 counter on this creature."

    staticAbility {
        ability = CantBlock()
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Ally").youControl()).enters()
        optional = true
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "51"
        artist = "Johann Bodin"
        flavorText = "\"I don't do tactics. I don't do guard duty. I do damage. Take it or leave it.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/3/33e0aa67-0ea9-4c50-8297-369ab486fd0f.jpg"
    }
}
