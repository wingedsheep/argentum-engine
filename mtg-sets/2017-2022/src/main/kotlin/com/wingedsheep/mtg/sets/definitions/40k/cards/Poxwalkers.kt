package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Poxwalkers = card("Poxwalkers") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 3
    toughness = 1
    oracleText = "Deathtouch\n" +
        "Curse of the Walking Pox — Whenever you cast a spell from anywhere other than your hand, return " +
        "this card from your graveyard to the battlefield tapped."

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.you.casts(requires = setOf(SpellCastPredicate.CastFromZoneOtherThan(Zone.HAND)))
        triggerZone = Zone.GRAVEYARD
        effect = Effects.Move(EffectTarget.Self, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD, placement = ZonePlacement.Tapped)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "49"
        artist = "Games Workshop"
        flavorText = "Poxwalkers are victims of the Walking Pox, a cruel virulence which rots the infected to death while keeping them conscious."
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca79cd21-daaa-4a1c-bab5-cc4c783994ae.jpg?1783920914"
    }
}
