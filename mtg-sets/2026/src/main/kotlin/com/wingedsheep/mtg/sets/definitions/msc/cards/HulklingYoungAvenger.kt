package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HulklingYoungAvenger = card("Hulkling, Young Avenger") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Kree Skrull Hero"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever you cast a noncreature spell, Hulkling becomes a copy of up to one other target creature " +
        "until end of turn, except his name is Hulkling, Young Avenger, he's 4/4, and he has flying and " +
        "this ability."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Noncreature)
        val t = target(TargetFilter.Creature.other(), optional = true)
        effect = Effects.EachPermanentBecomesCopyOfTarget(
            target = t,
            affected = EffectTarget.Self,
            duration = Duration.EndOfTurn,
            exceptions = CopyExceptions(
                nameOverride = "Hulkling, Young Avenger",
                powerOverride = 4, toughnessOverride = 4,
                addedKeywords = setOf(Keyword.FLYING),
                retainResolvingTriggeredAbility = true
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "689"
        artist = "Stephanie Hans"
        flavorText = "\"We're never alone. That's the deal. Forever.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/3/6358d9ec-7542-4364-8bba-ca29fe470338.jpg?1783903050"
    }
}
