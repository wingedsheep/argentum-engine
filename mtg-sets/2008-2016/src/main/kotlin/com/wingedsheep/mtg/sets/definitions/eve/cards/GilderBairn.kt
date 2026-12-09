package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Gilder Bairn
 * {1}{G/U}{G/U}
 * Creature — Ouphe
 * 1/3
 * {2}{G/U}, {Q}: Double the number of each kind of counter on target permanent.
 * ({Q} is the untap symbol.)
 *
 * `{Q}` is [Costs.Untap] (the Bairn must already be tapped); [Effects.DoubleAllCounters] doubles
 * every counter kind on the target independently, as on Vorel of the Hull Clade.
 */
val GilderBairn = card("Gilder Bairn") {
    manaCost = "{1}{G/U}{G/U}"
    colorIdentity = "UG"
    typeLine = "Creature — Ouphe"
    power = 1
    toughness = 3
    oracleText = "{2}{G/U}, {Q}: Double the number of each kind of counter on target permanent. " +
        "({Q} is the untap symbol.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{G/U}"), Costs.Untap)
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.DoubleAllCounters(permanent)
        description = "Double the number of each kind of counter on target permanent."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "152"
        artist = "Nils Hamm"
        flavorText = "Do the glowing trinkets show it the way home, or do they set a twisted path for someone " +
            "else to follow?"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0ca006ff-3a95-4821-bdb2-2d80e64b4abf.jpg?1783942660"
        ruling(
            "2008-08-01",
            "Gilder Bairn's ability will replicate each kind of counter on the targeted permanent, not just " +
                "+1/+1 or -1/-1 counters."
        )
    }
}
