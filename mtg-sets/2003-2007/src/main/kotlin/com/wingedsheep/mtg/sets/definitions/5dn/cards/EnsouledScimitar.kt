package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val EnsouledScimitar = card("Ensouled Scimitar") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "{3}: This artifact becomes a 1/5 Spirit artifact creature with flying until end of turn. " +
        "(Equipment that's a creature can't equip a creature.)\n" +
        "Equipped creature gets +1/+5.\n" +
        "Equip {2} ({2}: Attach to target creature you control. Equip only as a sorcery.)"

    activatedAbility {
        cost = Costs.Mana("{3}")
        effect = Effects.BecomeCreature(
            power = 1, toughness = 5, keywords = setOf(Keyword.FLYING),
            creatureTypes = setOf("Spirit"), addTypes = setOf(CardType.ARTIFACT.name)
        )
    }

    staticAbility {
        ability = ModifyStats(1, 5, GroupFilter.attachedCreature())
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "119"
        artist = "Edward P. Beard, Jr."
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9d2a16e2-ea98-4bf2-9e5c-7612d2dd039b.jpg?1783944382"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
    }
}
