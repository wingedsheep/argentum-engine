package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CaptainMarvelApexAvenger = card("Captain Marvel, Apex Avenger") {
    manaCost = "{5}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Human Kree Hero"
    power = 4
    toughness = 4
    oracleText = "Flying, double strike, indestructible\n" +
        "Whenever you put one or more counters on another creature, if it's not a Kree, you may put the " +
        "same number and kind of counters on Captain Marvel."

    keywords(Keyword.FLYING, Keyword.DOUBLE_STRIKE, Keyword.INDESTRUCTIBLE)

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature).getsCounters(by = Player.You)
        interveningIf = Conditions.TargetMatchesFilter(GameObjectFilter.Creature.notSubtype(Subtype("Kree")), EffectTarget.TriggeringEntity)
        effect = Effects.May(Effects.RepeatCounterPlacement(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "78"
        artist = "Julie Bell"
        flavorText = "Higher. Further. Faster. More."
        imageUri = "https://cards.scryfall.io/normal/front/5/1/516e14ce-9cc8-4be3-aacb-ba801f26a6bc.jpg?1783903271"
    }
}
