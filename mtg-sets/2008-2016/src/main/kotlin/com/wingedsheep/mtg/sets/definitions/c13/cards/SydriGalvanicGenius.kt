package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SydriGalvanicGenius = card("Sydri, Galvanic Genius") {
    manaCost = "{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Creature — Human Artificer"
    power = 2
    toughness = 2
    oracleText = "{U}: Target noncreature artifact becomes an artifact creature with power and toughness each equal " +
        "to its mana value until end of turn.\n" +
        "{W}{B}: Target artifact creature gains deathtouch and lifelink until end of turn."

    activatedAbility {
        cost = Costs.Mana("{U}")
        val artifact = target(TargetFilter(GameObjectFilter.Artifact.notCreature()))
        effect = Effects.BecomeCreatureWithManaValueStats(artifact, addTypes = setOf("ARTIFACT"))
    }

    activatedAbility {
        cost = Costs.Mana("{W}{B}")
        val creature = target(TargetFilter(GameObjectFilter.ArtifactCreature))
        effect = Effects.GrantKeyword(Keyword.DEATHTOUCH, creature) then
            Effects.GrantKeyword(Keyword.LIFELINK, creature)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "220"
        artist = "Terese Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a979eee2-56f2-4d8f-946f-a2667bf99cb5.jpg?1783939644"
        ruling("2013-10-17", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn’t matter how long the permanent has been a creature.")
        ruling("2013-10-17", "If the noncreature artifact had any other supertypes, types, or subtypes, it will keep those. In most cases, the artifact creature won’t have any creature types.")
        ruling("2013-10-17", "Multiple instances of deathtouch or lifelink on the same creature are redundant.")
        ruling("2013-10-17", "If an Equipment attached to a creature becomes a creature, it becomes unattached. An Equipment that is also a creature can’t equip another creature.")
    }
}
