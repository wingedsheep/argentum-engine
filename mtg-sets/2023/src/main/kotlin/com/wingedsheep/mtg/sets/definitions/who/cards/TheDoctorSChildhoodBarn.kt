package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PermanentsEnterTapped
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.OwnerDistribution

val TheDoctorSChildhoodBarn = card("The Doctor's Childhood Barn") {
    colorIdentity = ""
    typeLine = "Plane — Gallifrey"
    oracleText = "Creatures enter tapped.\nWhenever chaos ensues, for each opponent, choose up to one target nonland permanent that opponent controls. Untap those permanents. They phase out. They can't phase in for as long as The Doctor's Childhood Barn remains face up. When a player planeswalks, those permanents phase in."

    replacementEffect(PermanentsEnterTapped(
        appliesTo = EventPattern.ZoneChangeEvent(filter = GameObjectFilter.Creature, to = Zone.BATTLEFIELD)
    ))

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        targets(TargetFilter.NonlandPermanentOpponentControls, ownerDistribution = OwnerDistribution.UP_TO_ONE, distributeByController = true)
        effect = Effects.ForEachTarget(
            Effects.Untap(EffectTarget.ContextTarget(0)),
            Effects.PhaseOutUntilLeaves(EffectTarget.ContextTarget(0), returnsByAbility = true),
        )
    }

    triggeredAbility {
        trigger = VariantTriggers.planeswalkAway()
        effect = Effects.PhaseInLinkedToSource()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "579"
        artist = "John Di Giovanni"
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f4c583ab-ad15-436b-9151-8b4d212cbeda.jpg?1783914469"
        ruling("2023-10-13", "While a permanent is phased out, it's treated as though it doesn't exist. It can't be the target of spells or abilities, its static abilities have no effect on the game, its triggered abilities can't trigger, it can't attack or block, and so on.")
        ruling("2023-10-13", "A permanent phased out by The Doctor's Childhood Barn phases in during its controller's untap step as normal only if The Doctor's Childhood Barn is no longer face up. (This situation may occur in rare instances if the delayed triggered ability that would normally cause those permanents to phase in immediately is countered.)")
        ruling("2023-10-13", "Any continuous effects with a \"for as long as\" duration ignore phased-out objects. Any such effects will expire if their conditions are no longer met after ignoring the phased-out objects.")
        ruling("2023-10-13", "Phasing out doesn't cause any \"leaves the battlefield\" abilities to trigger. Similarly, phasing in won't cause any \"enters the battlefield\" abilities to trigger.")
        ruling("2023-10-13", "Choices made for permanents as they entered the battlefield are remembered when they phase in.")
        ruling("2023-10-13", "Each Aura and Equipment attached to a permanent that's phasing out also phases out. They will phase in with that permanent and still be attached to it. Similarly, permanents that phase out with counters phase in with those counters.")
        ruling("2023-10-13", "Any one-shot effects that are waiting \"until [this] leaves the battlefield,\" won't happen when a permanent phases out.")
    }
}
