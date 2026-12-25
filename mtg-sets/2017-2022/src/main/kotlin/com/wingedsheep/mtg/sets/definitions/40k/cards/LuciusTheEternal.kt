package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LuciusTheEternal = card("Lucius the Eternal") {
    manaCost = "{3}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Astartes Warrior"
    power = 5
    toughness = 3
    oracleText = "Haste\n" +
        "Armour of Shrieking Souls — When Lucius the Eternal dies, exile it and choose target creature an " +
        "opponent controls. When that creature leaves the battlefield, return this card from exile to the " +
        "battlefield under its owner's control."

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.dies()
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.Exile(EffectTarget.Self, fromZone = Zone.GRAVEYARD) then
            Effects.CreateDelayedTrigger(
            trigger = Triggers.self.leaves(),
            watchedTarget = t,
            fireOnce = true,
            expiry = DelayedTriggerExpiry.Never,
            effect = Effects.Move(EffectTarget.Self, Zone.BATTLEFIELD, fromZone = Zone.EXILE)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "130"
        artist = "Evan Shipard"
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b86f229-0cbd-4d32-a1dc-ea4b24f835f2.jpg?1783920843"
        ruling("2022-10-07", "If the target creature leaves the battlefield before Lucius the Eternal's ability resolves, Lucius will stay in your graveyard and will not be exiled or return to the battlefield.")
    }
}
