package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.RedirectZoneChange

/**
 * Blightsteel Colossus — Mirrodin Besieged #99 (canonical printing; reprinted in Secret Lair Drop).
 * {12} · Artifact Creature — Phyrexian Golem · 11/11
 *
 * Trample, infect, indestructible
 * If Blightsteel Colossus would be put into a graveyard from anywhere, reveal Blightsteel Colossus
 * and shuffle it into its owner's library instead.
 *
 * Same shape as Darksteel Colossus: the shuffle-back is a card-intrinsic (`selfOnly`) zone-change
 * replacement, so it applies from every zone — dying, being milled, discarded, or countered.
 */
val BlightsteelColossus = card("Blightsteel Colossus") {
    manaCost = "{12}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Phyrexian Golem"
    oracleText = "Trample, infect, indestructible\n" +
        "If Blightsteel Colossus would be put into a graveyard from anywhere, reveal Blightsteel " +
        "Colossus and shuffle it into its owner's library instead."
    power = 11
    toughness = 11
    keywords(Keyword.TRAMPLE, Keyword.INFECT, Keyword.INDESTRUCTIBLE)

    replacementEffect(
        RedirectZoneChange(
            newDestination = Zone.LIBRARY,
            appliesTo = EventPattern.ZoneChangeEvent(to = Zone.GRAVEYARD),
            selfOnly = true,
            placement = ZonePlacement.Shuffled,
            reveal = true,
        )
    )

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "99"
        artist = "Chris Rahn"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/7928bb14-7631-4830-a756-26d1ea832ba2.jpg?1783941371"
        ruling(
            "2020-08-07",
            "Damage that a creature with infect deals doesn't result in damage being marked on a creature " +
                "or a player losing life. Instead, it results in that many -1/-1 counters being put on that " +
                "creature or that many poison counters being given to that player. Damage dealt to " +
                "planeswalkers still results in that planeswalker losing that many loyalty counters."
        )
        ruling(
            "2020-08-07",
            "A player who has ten or more poison counters loses the game. This is a state-based action."
        )
        ruling(
            "2020-08-07",
            "The -1/-1 counters remain on the creature indefinitely. They're not removed if the creature " +
                "regenerates or the turn ends."
        )
        ruling(
            "2020-08-07",
            "Damage from a source with infect is damage in all respects. If the source with infect also has " +
                "lifelink, damage dealt by that source also causes its controller to gain that much life. " +
                "Damage from a source with infect can be prevented or redirected. Abilities that trigger on " +
                "damage being dealt will trigger if a source with infect deals damage, if appropriate."
        )
    }
}
