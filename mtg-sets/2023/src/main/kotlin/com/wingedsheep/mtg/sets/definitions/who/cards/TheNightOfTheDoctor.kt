package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TheNightOfTheDoctor = card("The Night of the Doctor") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after II.)\n" +
        "I — Destroy all creatures.\n" +
        "II — Return target legendary creature card from your graveyard to the battlefield. Put your " +
        "choice of a first strike, vigilance, or lifelink counter on it."

    sagaChapter(1) {
        effect = Effects.DestroyAll(GameObjectFilter.Creature)
    }

    sagaChapter(2) {
        val t = target(TargetFilter(GameObjectFilter.Creature.legendary().ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD) then Effects.ChooseAction(listOf(
            EffectChoice("First Strike", Effects.AddCounters(CounterType.FIRST_STRIKE, 1, t)),
            EffectChoice("Vigilance", Effects.AddCounters(CounterType.VIGILANCE, 1, t)),
            EffectChoice("Lifelink", Effects.AddCounters(CounterType.LIFELINK, 1, t))
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Borja Pindado"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/513d33fb-becc-4804-806a-764d08fc7b7d.jpg?1783914678"
    }
}
