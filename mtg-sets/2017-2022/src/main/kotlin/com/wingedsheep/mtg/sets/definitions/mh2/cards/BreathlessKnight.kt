package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BreathlessKnight = card("Breathless Knight") {
    manaCost = "{1}{W}{B}"
    colorIdentity = "BW"
    typeLine = "Creature — Spirit Knight"
    power = 2
    toughness = 2
    oracleText = "Flying, lifelink\n" +
        "Whenever this creature or another creature you control enters, if that creature entered from a graveyard or you cast it from a graveyard, put a +1/+1 counter on this creature."

    keywords(Keyword.FLYING, Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).enters()
        interveningIf = Conditions.TriggeringEntityEnteredOrWasCastFromGraveyard
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "187"
        artist = "Yeong-Hao Han"
        flavorText = "A deadly charge in eerie silence."
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c4785739-821d-49b0-a298-3c2b95e16972.jpg?1783926821"
    }
}
