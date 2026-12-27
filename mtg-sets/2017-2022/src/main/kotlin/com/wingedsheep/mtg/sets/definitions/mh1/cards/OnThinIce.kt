package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val OnThinIce = card("On Thin Ice") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Snow Enchantment — Aura"
    oracleText = "Enchant snow land you control\n" +
        "When this Aura enters, exile target creature an opponent controls until this Aura leaves the battlefield."

    auraTarget = TargetObject(filter = TargetFilter.LandYouControl.snow())

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.MoveUntilSourceLeaves(t, Zone.EXILE)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Lucas Graciano"
        flavorText = "He cursed the wind. He cursed the cold. But by stepping on the ice, he cursed himself."
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b7d4f6b0-ea17-4374-a80c-ba4dd207e9d6.jpg?1783933158"
        ruling("2019-06-14", "If On Thin Ice leaves the battlefield before its triggered ability resolves, the target creature won't be exiled.")
        ruling("2019-06-14", "If a token is exiled this way, it will cease to exist and won't return to the battlefield.")
        ruling("2019-06-14", "Auras attached to the exiled creature will be put into their owners' graveyards. Any Equipment will become unattached and remain on the battlefield. Any counters on the exiled creature will cease to exist.")
    }
}
