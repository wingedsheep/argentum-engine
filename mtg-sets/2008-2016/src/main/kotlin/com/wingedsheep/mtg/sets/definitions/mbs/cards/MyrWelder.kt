package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.DonorCards
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.HasAllActivatedAbilitiesOfCards
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Myr Welder
 * {3}
 * Artifact Creature — Myr
 * 1/4
 *
 * Imprint — {T}: Exile target artifact card from a graveyard.
 * This creature has all activated abilities of all cards exiled with it.
 *
 * The Dark Impostor shape over a graveyard target: the tap ability files the card in this
 * creature's linked-exile pile ([Effects.ExileLinkedToSource]), and [HasAllActivatedAbilitiesOfCards]
 * over `LINKED_EXILE` surfaces the pile's activated abilities — mana abilities included — with
 * Myr Welder as their source, so "{T}" taps it and self-references bind to it (2011-06-01 ruling).
 * "All cards" is unfiltered: only artifact cards can be exiled this way anyway.
 */
val MyrWelder = card("Myr Welder") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Myr"
    power = 1
    toughness = 4
    oracleText = "Imprint — {T}: Exile target artifact card from a graveyard.\n" +
        "This creature has all activated abilities of all cards exiled with it."

    activatedAbility {
        cost = Costs.Tap
        val exiled = target(TargetFilter(GameObjectFilter.Artifact, zone = Zone.GRAVEYARD))
        effect = Effects.ExileLinkedToSource(exiled)
        description = "Imprint — {T}: Exile target artifact card from a graveyard."
    }

    staticAbility {
        ability = HasAllActivatedAbilitiesOfCards(donors = DonorCards.LINKED_EXILE)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "118"
        artist = "Austin Hsu"
        flavorText = "Memnarch designed some myr to follow the levelers and reaffix lost parts. " +
            "Mirran partisans put that instinct to good use."
        imageUri = "https://cards.scryfall.io/normal/front/e/f/eff75f16-413c-4618-b766-67bd8ff4d161.jpg?1783941366"
        ruling(
            "2011-06-01",
            "Myr Welder has only the activated abilities of cards it exiles. It doesn't gain triggered " +
                "abilities or static abilities."
        )
        ruling(
            "2011-06-01",
            "Activated abilities contain a colon. They're generally written \"[Cost]: [Effect].\" Some " +
                "keywords are activated abilities; they have colons in their reminder text."
        )
        ruling(
            "2011-06-01",
            "If an activated ability of a card exiled with Myr Welder references the card it's printed on " +
                "by name, treat Myr Welder's version of that ability as though it referenced Myr Welder by " +
                "name instead. For example, if Lux Cannon (which says, in part, \"{T}: Put a charge counter " +
                "on Lux Cannon.\") has been exiled by Myr Welder, Myr Welder has the ability \"{T}: Put a " +
                "charge counter on Myr Welder.\""
        )
    }
}
