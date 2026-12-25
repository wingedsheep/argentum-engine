package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SunfrillImitator = card("Sunfrill Imitator") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dinosaur"
    power = 3
    toughness = 3
    oracleText = "Whenever this creature attacks, you may have it become a copy of another target Dinosaur you " +
        "control, except its name is Sunfrill Imitator and it has this ability."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        optional = true
        val t = target(TargetFilter(GameObjectFilter.Creature.youControl().withSubtype("Dinosaur")).other())
        effect = Effects.EachPermanentBecomesCopyOfTarget(
            target = t,
            affected = EffectTarget.Self,
            exceptions = CopyExceptions(
                nameOverride = "Sunfrill Imitator",
                retainResolvingTriggeredAbility = true
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "62"
        artist = "Brian Valeza"
        flavorText = "With a flare of plumage and an earthshaking bellow, it can scare off predators three times its size."
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d0b65a61-51bd-47eb-bc51-64270c12c8c3.jpg?1783913916"
        ruling("2023-11-10", "If Sunfrill Imitator copies a legendary creature, Sunfrill Imitator will also be legendary, but because its name remains Sunfrill Imitator, the \"legend rule\" won't cause either of them to be put into the graveyard.")
        ruling("2023-11-10", "If the copied creature has {X} in its mana cost, X is 0.")
        ruling("2023-11-10", "If the copied creature is a token, Sunfrill Imitator copies the original characteristics of that token as stated by the effect that created the token. Copying a token doesn't make Sunfrill Imitator a token. Similarly, if Sunfrill Imitator itself is a token, copying a nontoken permanent doesn't make it stop being a token.")
        ruling("2023-11-10", "If the copied creature is copying something else, then Sunfrill Imitator becomes a copy of whatever that creature is copying.")
        ruling("2023-11-10", "Sunfrill Imitator copies exactly what was printed on the original creature, with the listed exceptions (unless that creature is copying something else or is a token; see below). It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or any Auras or Equipment attached to it, or any non-copy effects that have changed its types, color, power and toughness, and so on.")
    }
}
