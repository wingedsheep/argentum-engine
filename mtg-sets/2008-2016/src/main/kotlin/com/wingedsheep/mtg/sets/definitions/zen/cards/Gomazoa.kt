package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Gomazoa
 * {2}{U}
 * Creature — Jellyfish
 * 0/3
 * Defender, flying
 * {T}: Put this creature and each creature it's blocking on top of their owners' libraries, then
 * those players shuffle.
 *
 * The source's combat pairing is gathered first — live while Gomazoa is on the battlefield, from
 * its last-known snapshot if it left before the ability resolved — and narrowed to the attacking
 * creatures in it: a creature is never attacking and blocking in the same combat, so the attackers
 * in Gomazoa's pairing are exactly the creatures it's blocking (and the creatures blocking it, if
 * it were ever attacking, are excluded). Then Gomazoa (only if still on the battlefield) and those
 * attackers are shuffled into their owners' libraries.
 */
val Gomazoa = card("Gomazoa") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Jellyfish"
    power = 0
    toughness = 3
    oracleText = "Defender, flying\n" +
        "{T}: Put this creature and each creature it's blocking on top of their owners' libraries, " +
        "then those players shuffle."

    keywords(Keyword.DEFENDER, Keyword.FLYING)

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Pipeline {
            val paired = gather(CardSource.LastKnownCombatPairedWithSource)
            val blocked = filter(paired, GameObjectFilter.Creature.attacking())
            run(Effects.ShuffleIntoLibrary(EffectTarget.Self, fromZone = Zone.BATTLEFIELD))
            move(blocked, CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Shuffled))
        }
        description = "{T}: Put this creature and each creature it's blocking on top of their " +
            "owners' libraries, then those players shuffle."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "46"
        artist = "Chippy"
        flavorText = "To explorers, \"point man\" is a polite way of saying \"gomazoa fodder.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/1/119d2661-ba22-4901-b89a-a0a8ec25d004.jpg?1783942165"
        ruling("2009-10-01", "Gomazoa's ability can be activated any time its controller has priority. It doesn't need to be blocking any creatures.")
        ruling("2009-10-01", "If Gomazoa isn't blocking a creature at the time its ability resolves, only Gomazoa is put on top of its owner's library, and only that player shuffles their library.")
    }
}
